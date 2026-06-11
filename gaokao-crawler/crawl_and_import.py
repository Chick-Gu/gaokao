"""
掌上高考数据采集 + 入库 一体化脚本
数据源: 掌上高考 (eol.cn) 公开 API
用法:
  python crawl_and_import.py                        # 全量（31省/4年）
  python crawl_and_import.py --test                 # 测试（5省/50校/1年）
  python crawl_and_import.py --skip-university      # 只采分数线
  python crawl_and_import.py --years 2024           # 单年
"""

import argparse
import json
import logging
import os
import random
import sys
import threading
import time
from concurrent.futures import ThreadPoolExecutor, as_completed
from typing import Dict, List, Optional, Set, Tuple

import pymysql
import requests
from requests.adapters import HTTPAdapter

# ── 配置 ─────────────────────────────────────────

UNIVERSITY_API = "https://api.eol.cn/web/api/"
SCORE_API = "https://static-data.gaokao.cn/www/2.0/schoolspecialscore"

PROVINCE_MAP = {
    11: '北京', 12: '天津', 13: '河北', 14: '山西', 15: '内蒙古',
    21: '辽宁', 22: '吉林', 23: '黑龙江', 31: '上海', 32: '江苏',
    33: '浙江', 34: '安徽', 35: '福建', 36: '江西', 37: '山东',
    41: '河南', 42: '湖北', 43: '湖南', 44: '广东', 45: '广西',
    46: '海南', 50: '重庆', 51: '四川', 52: '贵州', 53: '云南',
    54: '西藏', 61: '陕西', 62: '甘肃', 63: '青海', 64: '宁夏',
    65: '新疆'
}

HEADERS = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36",
    "Referer": "https://www.eol.cn/",
    "Accept": "application/json, text/plain, */*",
}

DELAY_MIN, DELAY_MAX = 0.1, 0.3
MAX_RETRIES = 2
PAGE_SIZE = 20
MAX_WORKERS = 16
IMPORT_BATCH = 2000

DB = {"host": "localhost", "port": 3306, "user": "root",
      "password": "root123456", "database": "gaokao_db", "charset": "utf8mb4"}

DATA_DIR = os.path.join(os.path.dirname(os.path.abspath(__file__)), "data")
os.makedirs(DATA_DIR, exist_ok=True)
PROGRESS_FILE = os.path.join(DATA_DIR, "crawl_progress.json")

logging.basicConfig(level=logging.INFO, format="%(asctime)s [%(levelname)s] %(message)s",
                    datefmt="%Y-%m-%d %H:%M:%S")
logger = logging.getLogger(__name__)

# ── HTTP 会话 ────────────────────────────────────

session = requests.Session()
session.headers.update(HEADERS)
session.mount("https://", HTTPAdapter(pool_connections=20, pool_maxsize=20))

# ── 工具函数 ────────────────────────────────────

def db_conn():
    return pymysql.connect(**DB, connect_timeout=10)

def delay():
    time.sleep(random.uniform(DELAY_MIN, DELAY_MAX))

def s_int(v) -> Optional[int]:
    """字符串/整数安全转 int，过滤无效值"""
    if v is None or v == '' or v == '-':
        return None
    try:
        return int(float(v))
    except (ValueError, TypeError):
        return None


def api_get(url: str) -> Optional[dict]:
    for _ in range(MAX_RETRIES):
        try:
            delay()
            r = session.get(url, timeout=30)
            if r.status_code == 404:
                return None
            if r.status_code in (500, 502, 503, 504, 429):
                continue
            r.raise_for_status()
            return r.json()
        except Exception:
            continue
    return None


def api_post(url: str, payload: dict) -> Optional[dict]:
    for _ in range(MAX_RETRIES):
        try:
            delay()
            r = session.post(url, data=payload, timeout=30)
            if r.status_code == 404:
                return None
            if r.status_code in (500, 502, 503, 504, 429):
                continue
            r.raise_for_status()
            return r.json()
        except Exception:
            continue
    return None


# ── 进度管理（线程安全） ─────────────────────────

class Progress:
    def __init__(self):
        self._done: Set[str] = set()
        self._lock = threading.Lock()
        self._load()

    def _load(self):
        if os.path.exists(PROGRESS_FILE):
            try:
                with open(PROGRESS_FILE, 'r', encoding='utf-8') as f:
                    self._done = set(json.load(f).get('done', []))
                logger.info(f"加载进度: {len(self._done)} 条")
            except Exception:
                pass

    def save(self):
        with self._lock:
            with open(PROGRESS_FILE, 'w', encoding='utf-8') as f:
                json.dump({'done': list(self._done)}, f, ensure_ascii=False)

    def is_done(self, k: str) -> bool:
        with self._lock:
            return k in self._done

    def mark(self, k: str):
        with self._lock:
            self._done.add(k)

    def reset(self):
        with self._lock:
            self._done = set()
            if os.path.exists(PROGRESS_FILE):
                os.remove(PROGRESS_FILE)


# ── 1. 大学采集 ──────────────────────────────────

def crawl_universities(province_ids: List[int]) -> List[Dict]:
    all_uni = []
    for pid in province_ids:
        pn = PROVINCE_MAP.get(pid, str(pid))
        logger.info(f"===== {pn} =====")
        page = 1
        while True:
            resp = api_post(UNIVERSITY_API, {
                "uri": "apidata/api/gkv3/school/lists",
                "province_id": pid, "page": page,
                "size": PAGE_SIZE, "request_type": 1,
            })
            if resp is None:
                break
            data = resp.get("data", {})
            if not isinstance(data, dict):
                break
            items = data.get("item", [])
            if not items:
                break
            for it in items:
                if not isinstance(it, dict):
                    continue
                all_uni.append({
                    "school_id": str(it.get("school_id") or it.get("id", "")),
                    "name": it.get("name", ""),
                    "province_id": pid,
                    "province_name": it.get("province_name", ""),
                    "city_name": it.get("city_name", ""),
                    "school_type": it.get("type_name", ""),
                    "nature_name": it.get("nature_name", ""),
                    "level_name": it.get("level_name", ""),
                    "dual_class_name": it.get("dual_class_name", ""),
                    "belong": it.get("belong", ""),
                    "f985": 1 if it.get("f985") == 1 else 0,
                    "f211": 1 if it.get("f211") == 1 else 0,
                    "logo_url": it.get("school_logo") or it.get("logo") or "",
                    "website": it.get("site") or "",
                    "address": it.get("address") or "",
                    "description": it.get("content") or "",
                })
            num = data.get("numFound", 0) or 0
            total = max(1, (num + PAGE_SIZE - 1) // PAGE_SIZE) if num else 1
            if page >= total:
                break
            page += 1
            logger.info(f"  {pn} p{page}/{total}")

    logger.info(f"大学采集完成: {len(all_uni)} 所")
    return all_uni


def import_universities(records: List[Dict]) -> int:
    conn, cur = db_conn(), None
    try:
        cur = conn.cursor()
        sql = """INSERT INTO universities
            (school_id,name,province_id,province_name,city_name,school_type,
             nature_name,level_name,dual_class_name,belong,f985,f211,
             logo_url,website,address,description)
        VALUES (%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s)
        ON DUPLICATE KEY UPDATE
            name=VALUES(name),province_id=VALUES(province_id),
            province_name=VALUES(province_name),city_name=VALUES(city_name),
            school_type=VALUES(school_type),nature_name=VALUES(nature_name),
            level_name=VALUES(level_name),dual_class_name=VALUES(dual_class_name),
            belong=VALUES(belong),f985=VALUES(f985),f211=VALUES(f211),
            logo_url=VALUES(logo_url),website=VALUES(website),
            address=VALUES(address),description=VALUES(description),
            updated_at=NOW()"""
        cnt = 0
        for r in records:
            cur.execute(sql, (
                r["school_id"], r["name"], r["province_id"], r["province_name"],
                r["city_name"], r["school_type"], r["nature_name"], r["level_name"],
                r["dual_class_name"], r["belong"], r["f985"], r["f211"],
                r["logo_url"], r["website"], r["address"],
                (r.get("description") or "")[:5000],
            ))
            cnt += 1
            if cnt % 200 == 0:
                conn.commit()
        conn.commit()
        logger.info(f"大学入库: {cnt}")
        return cnt
    finally:
        if cur: cur.close()
        conn.close()


# ── 2. 分数线采集 ────────────────────────────────

def _extract_items(data: dict) -> List[dict]:
    """提取 API 响应中的 item，按 (专业名,分,批次) 去重"""
    seen, result = set(), []

    def collect(lst):
        for it in lst:
            if not isinstance(it, dict):
                continue
            k = (it.get("spname") or it.get("sp_name") or "",
                 s_int(it.get("min")),
                 it.get("local_batch_name") or it.get("batch") or "")
            if k not in seen:
                seen.add(k)
                result.append(it)

    if isinstance(data, dict):
        if "item" in data and isinstance(data["item"], list):
            collect(data["item"])
        for v in data.values():
            if isinstance(v, dict) and "item" in v:
                collect(v["item"])
    return result


def _crawl_one(sid: str, year: int, pid: int,
               progress: Progress) -> Tuple[Optional[dict], List[dict]]:
    key = f"{sid}_{year}_{pid}"
    if progress.is_done(key):
        return None, []

    resp = api_get(f"{SCORE_API}/{sid}/{year}/{pid}.json")
    if resp is None:
        progress.mark(key)
        return None, []

    items = _extract_items(resp.get("data", {}))
    if not items:
        progress.mark(key)
        return None, []

    scores, majors = [], []
    for it in items:
        mn = s_int(it.get("min"))
        if mn is None or mn <= 0:
            continue
        sp = (it.get("spname") or it.get("sp_name") or "")[:500]
        if not sp:
            continue
        sec = s_int(it.get("min_section"))
        if sec is not None and (sec < 1 or sec > 1_000_000):
            sec = None
        mx = s_int(it.get("max"))
        av = s_int(it.get("average"))
        lq = s_int(it.get("lq_num") or it.get("num"))

        scores.append({"min": mn, "max": mx, "avg": av, "min_section": sec})
        majors.append({
            "school_id": sid, "year": year, "province_id": pid,
            "sp_name": sp,
            "sg_name": str(it.get("sg_name") or it.get("sg") or "")[:500],
            "sg_info": str(it.get("sg_info") or it.get("sginfo") or "")[:500],
            "level1_name": str(it.get("level1_name") or ""),
            "level2_name": str(it.get("level2_name") or ""),
            "level3_name": str(it.get("level3_name") or ""),
            "local_batch_name": str(it.get("local_batch_name") or it.get("batch") or ""),
            "zslx_name": str(it.get("zslx_name") or it.get("zslx") or ""),
            "type": str(it.get("type") or ""),
            "min_score": mn, "max_score": mx,
            "average_score": av, "min_section": sec,
            "lq_num": str(lq) if lq is not None else None,
        })

    adm = None
    if scores:
        bn = ""
        for it in items:
            b = it.get("local_batch_name") or it.get("batch")
            if b:
                bn = str(b); break
        sm = [s["min"] for s in scores]
        smx = [s["max"] for s in scores if s["max"] is not None]
        sa = [s["avg"] for s in scores if s["avg"] is not None]
        ss = [s["min_section"] for s in scores if s["min_section"] is not None]
        adm = {
            "school_id": sid, "year": year, "province_id": pid,
            "province_name": PROVINCE_MAP.get(pid, ""),
            "batch_name": bn, "zslx_name": None, "type": None,
            "min_score": min(sm),
            "max_score": max(smx) if smx else max(sm),
            "average_score": sum(sa) // len(sa) if sa else sum(sm) // len(sm),
            "min_section": min(ss) if ss else None,
            "lq_num": str(len(scores)), "major_type": None,
        }

    progress.mark(key)
    return adm, majors


def crawl_scores(school_ids: List[str], years: List[int],
                 province_ids: List[int], progress: Progress):
    tasks = [(s, y, p) for s in school_ids for y in years for p in province_ids
             if not progress.is_done(f"{s}_{y}_{p}")]
    logger.info(f"===== {len(tasks)} 个任务, {MAX_WORKERS} 线程 =====")

    adm_buf, maj_buf = [], []
    done = 0

    with ThreadPoolExecutor(max_workers=MAX_WORKERS) as ex:
        futs = {ex.submit(_crawl_one, s, y, p, progress): (s, y, p) for s, y, p in tasks}
        for fut in as_completed(futs):
            done += 1
            try:
                a, m = fut.result()
                if a: adm_buf.append(a)
                if m: maj_buf.extend(m)
            except Exception as e:
                logger.error(f"异常 {futs[fut]}: {e}")

            if len(maj_buf) >= IMPORT_BATCH:
                import_major_scores(maj_buf); maj_buf = []
            if len(adm_buf) >= IMPORT_BATCH:
                import_admission_data(adm_buf); adm_buf = []
            if done % 500 == 0:
                logger.info(f"  进度: {done}/{len(tasks)}")
                progress.save()

    if adm_buf: import_admission_data(adm_buf)
    if maj_buf: import_major_scores(maj_buf)
    progress.save()
    logger.info(f"===== 完成: {done} 个任务 =====")


def import_admission_data(records: List[Dict]) -> int:
    conn, cur = db_conn(), None
    try:
        cur = conn.cursor()
        sql = """INSERT INTO admission_data
            (school_id,year,province_id,province_name,batch_name,zslx_name,
             type,min_score,max_score,average_score,min_section,lq_num,major_type)
        VALUES (%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s)
        ON DUPLICATE KEY UPDATE
            province_name=VALUES(province_name),batch_name=VALUES(batch_name),
            min_score=VALUES(min_score),max_score=VALUES(max_score),
            average_score=VALUES(average_score),min_section=VALUES(min_section),
            lq_num=VALUES(lq_num),updated_at=NOW()"""
        cnt = 0
        for r in records:
            cur.execute(sql, (
                r["school_id"], r["year"], r["province_id"], r.get("province_name"),
                r.get("batch_name"), r.get("zslx_name"), r.get("type"),
                r.get("min_score"), r.get("max_score"), r.get("average_score"),
                r.get("min_section"), r.get("lq_num"), r.get("major_type"),
            )); cnt += 1
            if cnt % 500 == 0: conn.commit()
        conn.commit()
        logger.info(f"录取入库: {cnt}")
        return cnt
    finally:
        if cur: cur.close()
        conn.close()


def import_major_scores(records: List[Dict]) -> int:
    conn, cur = db_conn(), None
    try:
        cur = conn.cursor()
        sql = """INSERT INTO major_scores
            (school_id,year,province_id,sp_name,sg_name,sg_info,
             level1_name,level2_name,level3_name,local_batch_name,zslx_name,
             type,min_score,max_score,average_score,min_section,lq_num)
        VALUES (%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s)
        ON DUPLICATE KEY UPDATE
            min_score=VALUES(min_score),max_score=VALUES(max_score),
            average_score=VALUES(average_score),min_section=VALUES(min_section),
            lq_num=VALUES(lq_num),updated_at=NOW()"""
        cnt = 0
        for r in records:
            cur.execute(sql, (
                r["school_id"], r["year"], r["province_id"],
                r.get("sp_name") or "", r.get("sg_name") or "", r.get("sg_info") or "",
                r.get("level1_name") or "", r.get("level2_name") or "", r.get("level3_name") or "",
                r.get("local_batch_name") or "", r.get("zslx_name") or "", r.get("type") or "",
                r.get("min_score"), r.get("max_score"), r.get("average_score"),
                r.get("min_section"), r.get("lq_num"),
            )); cnt += 1
            if cnt % 500 == 0: conn.commit()
        conn.commit()
        logger.info(f"专业入库: {cnt}")
        return cnt
    finally:
        if cur: cur.close()
        conn.close()


# ── 3. 数据修复 ──────────────────────────────────

def fix_university_data():
    conn, cur = db_conn(), None
    try:
        cur = conn.cursor()
        # 补充 province_id
        for pid, pn in PROVINCE_MAP.items():
            cur.execute("UPDATE universities SET province_id=%s WHERE province_name=%s AND province_id IS NULL", (pid, pn))
        conn.commit()
        cur.execute("SELECT COUNT(*) FROM universities WHERE f985=1")
        c985 = cur.fetchone()[0]
        cur.execute("SELECT COUNT(*) FROM universities WHERE f211=1")
        c211 = cur.fetchone()[0]
        cur.execute("SELECT COUNT(*) FROM universities")
        t = cur.fetchone()[0]
        logger.info(f"大学: {t} 所, 985={c985}, 211={c211}")
    finally:
        if cur: cur.close()
        conn.close()


# ── 主流程 ──────────────────────────────────────

def main():
    p = argparse.ArgumentParser(description="掌上高考数据采集")
    p.add_argument("--test", action="store_true")
    p.add_argument("--provinces", type=str, default=None)
    p.add_argument("--years", type=str, default="2022,2023,2024,2025")
    p.add_argument("--skip-university", action="store_true")
    p.add_argument("--skip-score", action="store_true")
    p.add_argument("--reset-progress", action="store_true")
    p.add_argument("--max-schools", type=int, default=None)
    args = p.parse_args()

    if args.test:
        pids, yrs, mx = [11, 31, 32, 33, 44], [2024], 50
    else:
        pids = [int(x) for x in args.provinces.split(",")] if args.provinces else list(PROVINCE_MAP.keys())
        yrs, mx = [int(x) for x in args.years.split(",")], args.max_schools

    progress = Progress()
    if args.reset_progress:
        progress.reset()

    # 1. 大学
    if not args.skip_university:
        unis = crawl_universities(pids)
        if unis:
            import_universities(unis)
        fix_university_data()

    # 2. 分数线
    if not args.skip_score:
        conn, cur = db_conn(), None
        try:
            cur = conn.cursor()
            cur.execute("SELECT school_id FROM universities ORDER BY school_id")
            ids = [r[0] for r in cur.fetchall()]
        finally:
            if cur: cur.close()
            conn.close()
        if mx:
            ids = ids[:mx]
        crawl_scores(ids, yrs, pids, progress)

    # 3. 统计
    conn, cur = db_conn(), None
    try:
        cur = conn.cursor()
        cur.execute("SELECT COUNT(*) FROM universities"); u = cur.fetchone()[0]
        cur.execute("SELECT COUNT(*) FROM admission_data"); a = cur.fetchone()[0]
        cur.execute("SELECT COUNT(*) FROM major_scores"); m = cur.fetchone()[0]
        cur.execute("SELECT COUNT(*) FROM universities WHERE f985=1"); c9 = cur.fetchone()[0]
        cur.execute("SELECT COUNT(*) FROM universities WHERE f211=1"); c2 = cur.fetchone()[0]
    finally:
        if cur: cur.close()
        conn.close()

    logger.info("=" * 50)
    logger.info(f"大学: {u} 所 (985={c9}, 211={c2})")
    logger.info(f"录取: {a} 条  专业: {m} 条")
    logger.info("=" * 50)


if __name__ == "__main__":
    main()
