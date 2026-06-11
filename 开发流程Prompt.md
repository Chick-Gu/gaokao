# 高考志愿填报系统 — 开发流程 Prompt

## 项目结构

```
gaokao-project/
├── docker-compose.yml          # MySQL + Redis + MinIO
├── sql/init.sql                # 建表（含唯一约束）
├── gaokao-crawler/
│   ├── crawl_and_import.py     # 一体化爬虫
│   ├── requirements.txt        # requests, pymysql
│   └── data/crawl_progress.json
├── gaokao-server/              # Spring Boot 3.2 + MyBatis-Plus
│   └── src/main/java/com/gaokao/
│       ├── controller/         # University/Admission/Volunteer/Major/User/Admin
│       ├── service/            # VolunteerService（核心推荐算法）
│       ├── entity/             # University/AdmissionData/User/VolunteerPlan
│       ├── mapper/             # MyBatis-Plus Mapper
│       ├── common/             # Result/JwtUtil/PageResult
│       └── config/             # CorsConfig/WebConfig/AuthInterceptor/DataInitializer
├── gaokao-uniapp/              # Vue 3 + Vite + Pinia（非 uni-app，标准 H5）
│   └── src/
│       ├── pages/              # index/university/score/volunteer/major/user/login/admin
│       ├── components/         # SchoolCard
│       ├── api/                # university/admission/volunteer/request
│       └── store/              # Pinia（volunteerStore）
└── doc/
    ├── 开发流程Prompt.md
    ├── 一键采集任务.md
    └── 数据格式.md
```

## 执行顺序

```
Phase 1: 数据库 + 爬虫 → Phase 2: 后端 API → Phase 3: 前端 → Phase 4: 联调
```

---

## Phase 1: 数据库 + 数据采集

### 1.1 建表 `sql/init.sql`

8 张表，直接包含唯一约束：

| 表 | 关键约束 |
|----|---------|
| `universities` | `UNIQUE KEY uk_school_id (school_id)` |
| `admission_data` | `UNIQUE KEY uk_adm (school_id, year, province_id, batch_name(64))` |
| `major_scores` | `UNIQUE KEY uk_major (school_id, year, province_id, sp_name(50), local_batch_name(20), zslx_name(20))` |
| `provinces` | 31 条 INSERT |
| `users` / `user_favorites` / `volunteer_plans` / `score_lines` | |

**关键字段长度**：`sp_name`/`sg_name`/`sg_info` = VARCHAR(512)，`level1/2/3_name` = VARCHAR(256)（掌上高考 API 返回的专业名可达 500 字符）

### 1.2 启动 Docker + 导入

```bash
docker-compose up -d
docker exec -i gaokao_mysql mysql -uroot -proot123456 -e "DROP DATABASE IF EXISTS gaokao_db; CREATE DATABASE gaokao_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
docker exec -i gaokao_mysql mysql -uroot -proot123456 gaokao_db --default-character-set=utf8mb4 < sql/init.sql
```

### 1.3 运行爬虫

```bash
cd gaokao-crawler
pip install requests pymysql
rm -f data/crawl_progress.json
nohup python crawl_and_import.py > ../crawl.log 2>&1 &
```

耗时约 3-4 小时（16 线程并发，367,908 任务）。进度查看：`tail -2 ../crawl.log`

### 1.4 数据清洗

爬虫完成后必须清洗异常数据：

```sql
-- 1. 位次<200 且 分数<500 → 异常（如民办学校批次内排名误作全省位次）
UPDATE admission_data SET min_section = NULL WHERE min_section BETWEEN 1 AND 200 AND min_score < 500;

-- 2. 位次<1000 且 分数<200 → 极端异常
UPDATE admission_data SET min_section = NULL WHERE min_section BETWEEN 1 AND 1000 AND min_score < 200;

-- 3. 非普通批次的位次是批次内排名，不是全省位次
UPDATE admission_data SET min_section = NULL
WHERE min_section IS NOT NULL AND min_section > 0
  AND (batch_name LIKE '%艺术%' OR batch_name LIKE '%体育%'
    OR batch_name LIKE '%提前%' OR batch_name LIKE '%B段%'
    OR batch_name LIKE '%专科%');
```

### 1.5 验收

- 大学 ~3,000 所（985=38，211=108，含分校区）
- 录取数据 ~13 万条（清洗后有位次约 8.4 万条，覆盖率 61%）
- 专业数据 ~185 万条
- 清华/北大/浙大等顶尖高校在主要省份有位次数据

---

## Phase 2: 后端 API

### 2.1 Controller 层

#### `UniversityController`（公开）
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/university/list` | 分页筛选（province, level, nature） |
| GET | `/api/university/search` | 名称模糊搜索 |
| GET | `/api/university/{schoolId}` | 详情 |

#### `AdmissionController`（公开）
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/admission/byScore` | 按省份+年份+科类查分数线，`type=NULL` 兜底 |
| GET | `/api/admission/bySchool` | 某校录取数据 |

#### `MajorController`（公开）
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/major/search` | 专业搜索（keyword, province, year, minScore, maxRank） |
| GET | `/api/major/bySchool` | 某校开设专业 |

#### `VolunteerController`
| 方法 | 路径 | 认证 | 说明 |
|------|------|------|------|
| POST | `/api/volunteer/recommend` | 公开 | 位次法推荐 |
| POST | `/api/volunteer/plan` | 需登录 | 保存方案 |
| GET | `/api/volunteer/plans` | 需登录 | 方案列表 |

#### `UserController`
| 方法 | 路径 | 认证 | 说明 |
|------|------|------|------|
| POST | `/api/user/login` | 公开 | 手机号登录/自动注册，返回 JWT |
| GET | `/api/user/me` | 需登录 | 当前用户信息 |
| PUT | `/api/user/me` | 需登录 | 更新昵称 |
| DELETE | `/api/user/me` | 需登录 | 注销账号（admin 不可） |

#### `AdminController`（需 admin 角色）
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/admin/users` | 用户列表（分页+搜索） |
| POST | `/api/admin/users` | 创建/编辑用户 |
| DELETE | `/api/admin/users/{id}` | 删除用户 |
| POST | `/api/admin/users/batch-delete` | 批量删除 |
| GET | `/api/admin/stats` | 统计（总数/管理员数/今日新增） |

### 2.2 认证体系

- **JWT**：`JwtUtil.java`，7 天有效期，payload 含 `userId` + `role`
- **拦截器**：`AuthInterceptor.java`，公开接口白名单放行，其他需 `Bearer` token
- **种子管理员**：`DataInitializer.java`，首次启动自动创建 `phone=admin` 的管理员
- **角色**：`user`（普通用户）/ `vip`（预留）/ `admin`（管理员）

### 2.3 推荐算法（核心）

**位次法 + 分数兜底**：

```
1. 查询该省近4年所有录取数据（含无位次的）
2. 去重：同 school_id 保留最近一年，优先有位次的记录
3. 分数→位次估算：用该省有位次的记录拟合 rankPerPoint，无位次的学校用分数反推
4. diffRate = (学校位次 - 用户位次) / 用户位次

分类：
  冲一冲: diff ∈ [-0.60, -0.15)  匹配率 25%-50%
  稳一稳: diff ∈ [-0.15,  0.50]  匹配率 50%-80%
  保一保: diff ∈ ( 0.50,   ∞  )  匹配率 80%-99%

排序：985 > 211 > 同省优先 > 匹配率
每类取 top 50
```

### 2.4 配置

`application-dev.yml`:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/gaokao_db?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: root123456
server:
  port: 8080
```

### 2.5 验收

- 院校查询返回正确 985/211 标签
- 分数线查询返回真实数据，从高到低排序
- 推荐结果：冲/稳/保合理，同省学校优先，匹配率正确
- 管理员登录后可 CRUD 用户
- 普通用户可注销自己

---

## Phase 3: 前端

### 3.1 技术栈

**Vue 3 + Vite + Pinia + Vue Router**（标准 H5，非 uni-app）

> uni-app 3.x 的 npm 包版本冲突严重（@vue/shared 版本不存在），改用标准 Vue 3 + Vite 实现 H5 端，后续可通过 Capacitor 打包 App。

### 3.2 页面

| 路径 | 页面 | 功能 |
|------|------|------|
| `/` | 首页 | Hero 统计 + 四个快捷入口（智能填报/专业查找/院校浏览/分数线） |
| `/university` | 院校列表 | 省份/层次/性质筛选 + 搜索 + 分页 |
| `/university/detail` | 院校详情 | 基本信息 + 浙江2024专业列表 |
| `/score` | 分数线查询 | 省份+年份+科类，结果从高到低 |
| `/volunteer` | 志愿填报 | 位次必填，分数选填 |
| `/volunteer/result` | 推荐结果 | 冲/稳/保三栏，SchoolCard 组件 |
| `/major` | 专业查找 | 关键词+省份+年份+分数位次筛选 |
| `/login` | 登录 | 手机号登录/自动注册 |
| `/user` | 个人中心 | 显示昵称+退出登录+管理员入口 |
| `/admin` | 管理后台 | 用户列表+CRUD+批量删除+统计 |

### 3.2 设计风格

暖色系（非 AI 蓝色）：
- 主色：暗红 `#b84644` / 陶土 `#c75b4a` / 暖金 `#d4a373`
- 背景：奶油色 `#f5f0eb`
- 文字：深棕 `#3d2c2c`
- 次要文字：`#a0897c`

### 3.3 API 封装

```javascript
// api/request.js — fetch 封装，自动带 /api 前缀
// api/volunteer.js — recommend, savePlan, getPlans
// api/university.js — list, search, detail
// api/admission.js — byScore, bySchool
```

### 3.4 Vite 代理

```javascript
// vite.config.js
server: {
  port: 5174,
  proxy: { '/api': { target: 'http://localhost:8080', changeOrigin: true } }
}
```

---

## Phase 4: 启动与验证

```bash
# 1. Docker
docker-compose up -d

# 2. 后端
cd gaokao-server && mvn spring-boot:run -DskipTests

# 3. 前端
cd gaokao-uniapp && npm run dev
```

访问 http://localhost:5174

**端到端测试**：
1. 首页 → 点击「查院校」→ 筛选 985 → 清华大学标签正确
2. 首页 → 「查分数线」→ 北京 2024 → 数据从高到低
3. 首页 → 「智能填报」→ 输入浙江位次 400 → 冲(人大)/稳(南大)/保(武大)
4. 首页 → 「查专业」→ 搜索「计算机」→ 浙江 2024 → 浙大/上交/南大
5. 登录页 → 输入 admin → 进入管理后台 → 查看用户列表
6. 个人中心 → 退出登录 → 回到首页

---

## 禁止事项

- 禁止 mock 数据，全部来自掌上高考真实采集
- 禁止跳过唯一约束，init.sql 直接包含
- 禁止分数参与推荐，算法只用位次
- 禁止不清洗就使用数据（艺术/体育/提前批位次是批次内排名）
