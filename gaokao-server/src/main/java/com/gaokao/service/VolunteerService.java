package com.gaokao.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gaokao.entity.AdmissionData;
import com.gaokao.entity.University;
import com.gaokao.entity.VolunteerPlan;
import com.gaokao.mapper.AdmissionDataMapper;
import com.gaokao.mapper.UniversityMapper;
import com.gaokao.mapper.VolunteerPlanMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class VolunteerService {

    private final AdmissionDataMapper admissionMapper;
    private final UniversityMapper universityMapper;
    private final VolunteerPlanMapper planMapper;

    private static final int RUSH = 50, STABLE = 50, SAFE = 50;

    // ── RecommendResult DTO ──
    public static class R {
        public String schoolId, schoolName, provinceName, cityName, levelName, natureName;
        public String schoolType, belong, logoUrl, dualClassName, batch, category;
        public Integer f985, f211, minScore, avgScore, minRank, year;
        public Double matchRate;

        public String getSchoolId() { return schoolId; }
        public String getSchoolName() { return schoolName; }
        public String getProvinceName() { return provinceName; }
        public String getCityName() { return cityName; }
        public String getLevelName() { return levelName; }
        public String getNatureName() { return natureName; }
        public String getSchoolType() { return schoolType; }
        public String getBelong() { return belong; }
        public String getLogoUrl() { return logoUrl; }
        public String getDualClassName() { return dualClassName; }
        public String getBatch() { return batch; }
        public String getCategory() { return category; }
        public Integer getF985() { return f985; }
        public Integer getF211() { return f211; }
        public Integer getMinScore() { return minScore; }
        public Integer getAvgScore() { return avgScore; }
        public Integer getMinRank() { return minRank; }
        public Integer getYear() { return year; }
        public Double getMatchRate() { return matchRate; }
    }

    // ── Recommend API ──
    public Map<String, List<R>> recommend(String province, String type, Integer score, Integer section, Integer year) {
        if (section == null || section <= 0) section = 50000;

        List<Integer> years = new ArrayList<>();
        int qy = year != null ? year : LocalDateTime.now().getYear() - 1;
        for (int y = qy; y >= qy - 3; y--) years.add(y);

        // 查询目标省份所有录取数据（包含有位次和无位次的）
        LambdaQueryWrapper<AdmissionData> w = new LambdaQueryWrapper<>();
        w.eq(AdmissionData::getProvinceName, province)
         .and(q -> q.eq(AdmissionData::getType, type).or().isNull(AdmissionData::getType))
         .in(AdmissionData::getYear, years)
         .orderByDesc(AdmissionData::getYear);

        List<AdmissionData> data = admissionMapper.selectList(w);
        if (!data.isEmpty()) return byAdmissionData(data, section, province);
        return byFallback(province, section);
    }

    // ── 位次法推荐（核心：位次优先，分数兜底） ──
    private Map<String, List<R>> byAdmissionData(List<AdmissionData> data, int userSection, String province) {
        // 去重，保留最近一年（优先有位次的记录）
        Map<String, AdmissionData> latest = new LinkedHashMap<>();
        for (AdmissionData d : data) {
            String k = d.getSchoolId();
            AdmissionData old = latest.get(k);
            if (old == null) { latest.put(k, d); }
            else if (d.getMinSection() != null && old.getMinSection() == null) { latest.put(k, d); }
            else if (d.getYear() > old.getYear()) { latest.put(k, d); }
        }

        // 估算该省份分数→位次的换算关系（从有位次的记录中学习）
        // rank ≈ rankPerPoint * (maxScore - score) + baseOffset
        List<AdmissionData> withRank = data.stream()
            .filter(d -> d.getMinSection() != null && d.getMinSection() > 0 && d.getMinScore() != null && d.getMinScore() > 0)
            .collect(Collectors.toList());

        double rankPerPoint = 500; // 默认：每差1分位次差500
        if (withRank.size() >= 3) {
            // 用线性拟合：取最高分和最低分之间的斜率
            AdmissionData top = withRank.stream().min(Comparator.comparingInt(AdmissionData::getMinSection)).orElse(null);
            AdmissionData bot = withRank.stream().max(Comparator.comparingInt(AdmissionData::getMinSection)).orElse(null);
            if (top != null && bot != null && bot.getMinScore() < top.getMinScore()) {
                rankPerPoint = (double)(bot.getMinSection() - top.getMinSection()) / (top.getMinScore() - bot.getMinScore());
            }
        }

        // 查大学信息
        List<String> ids = new ArrayList<>(latest.keySet());
        Map<String, University> uniMap = new HashMap<>();
        if (!ids.isEmpty()) {
            universityMapper.selectList(new LambdaQueryWrapper<University>().in(University::getSchoolId, ids))
                .forEach(u -> uniMap.put(u.getSchoolId(), u));
        }

        List<R> rush = new ArrayList<>(), stable = new ArrayList<>(), safe = new ArrayList<>();

        for (AdmissionData d : latest.values()) {
            Integer mr = d.getMinSection();
            // 如果位次为空，用分数估算位次
            if (mr == null || mr <= 0) {
                if (d.getMinScore() != null && d.getMinScore() > 0 && withRank.size() >= 3) {
                    // 找分数最接近的已知位次记录来估算
                    final int sc = d.getMinScore();
                    AdmissionData nearest = withRank.stream()
                        .min(Comparator.comparingInt(r -> Math.abs(r.getMinScore() - sc)))
                        .orElse(null);
                    if (nearest != null && nearest.getMinSection() != null) {
                        mr = nearest.getMinSection() + (int)((nearest.getMinScore() - sc) * rankPerPoint);
                        if (mr < 1) mr = 1;
                    }
                }
                if (mr == null || mr <= 0) continue;
            }
            double diff = (mr - userSection) / (double) userSection;
            R r = buildR(d, uniMap.get(d.getSchoolId()));

            if (diff >= -0.60 && diff < -0.15) {
                r.category = "rush";
                r.matchRate = Math.round(Math.max(25, Math.min(50, 25 + (0.60 + diff) / 0.45 * 25)) * 100.0) / 100.0;
                rush.add(r);
            } else if (diff >= -0.15 && diff <= 0.50) {
                r.category = "stable";
                r.matchRate = Math.round(Math.max(50, Math.min(80, 50 + (0.50 - Math.abs(diff)) / 0.65 * 30)) * 100.0) / 100.0;
                stable.add(r);
            } else if (diff > 0.50) {
                r.category = "safe";
                r.matchRate = Math.round(Math.max(80, Math.min(99, 99 - Math.min((diff - 0.50) / 5.0, 1.0) * 19)) * 100.0) / 100.0;
                safe.add(r);
            }
        }

        return buildResult(rush, stable, safe, province);
    }

    // ── 兜底推荐 ──
    private Map<String, List<R>> byFallback(String province, int userSection) {
        LambdaQueryWrapper<University> w = new LambdaQueryWrapper<>();
        w.eq(University::getProvinceName, province)
         .orderByDesc(University::getF985).orderByDesc(University::getF211);
        List<University> unis = universityMapper.selectList(w);
        if (unis.isEmpty()) {
            unis = universityMapper.selectList(
                new LambdaQueryWrapper<University>()
                    .orderByDesc(University::getF985).orderByDesc(University::getF211)
                    .last("LIMIT 50"));
        }

        List<R> rush = new ArrayList<>(), stable = new ArrayList<>(), safe = new ArrayList<>();
        for (University u : unis) {
            int base = 50000;
            if (u.getF985() != null && u.getF985() == 1) base = 3000;
            else if (u.getF211() != null && u.getF211() == 1) base = 10000;
            else if ("双一流".equals(u.getDualClassName())) base = 15000;
            int sim = base + (int)(Math.random() * 5000 - 2500);

            R r = new R();
            r.schoolId = u.getSchoolId(); r.schoolName = u.getName();
            r.provinceName = u.getProvinceName(); r.cityName = u.getCityName();
            r.levelName = u.getLevelName(); r.natureName = u.getNatureName();
            r.schoolType = u.getSchoolType(); r.belong = u.getBelong();
            r.logoUrl = u.getLogoUrl(); r.dualClassName = u.getDualClassName();
            r.f985 = u.getF985(); r.f211 = u.getF211();
            r.minRank = sim; r.year = 2024;

            double diff = (sim - userSection) / (double) userSection;
            if (diff >= -0.60 && diff < -0.15) {
                r.category = "rush";
                r.matchRate = Math.round(Math.max(25, Math.min(50, 25 + (0.60 + diff) / 0.45 * 25)) * 100.0) / 100.0;
                rush.add(r);
            } else if (diff >= -0.15 && diff <= 0.50) {
                r.category = "stable";
                r.matchRate = Math.round(Math.max(50, Math.min(80, 50 + (0.50 - Math.abs(diff)) / 0.65 * 30)) * 100.0) / 100.0;
                stable.add(r);
            } else if (diff > 0.50) {
                r.category = "safe";
                r.matchRate = Math.round(Math.max(80, Math.min(99, 99 - Math.min((diff - 0.50) / 5.0, 1.0) * 19)) * 100.0) / 100.0;
                safe.add(r);
            }
        }
        return buildResult(rush, stable, safe, null); // Fallback doesn't have province context
    }

    private Map<String, List<R>> buildResult(List<R> rush, List<R> stable, List<R> safe, String userProvince) {
        Comparator<R> cmp = (a, b) -> {
            int c = Integer.compare(b.f985 == null ? 0 : b.f985, a.f985 == null ? 0 : a.f985);
            if (c != 0) return c;
            c = Integer.compare(b.f211 == null ? 0 : b.f211, a.f211 == null ? 0 : a.f211);
            if (c != 0) return c;
            // 同省学校优先
            boolean aLocal = userProvince != null && userProvince.equals(a.provinceName);
            boolean bLocal = userProvince != null && userProvince.equals(b.provinceName);
            if (aLocal != bLocal) return aLocal ? -1 : 1;
            return Double.compare(b.matchRate == null ? 0 : b.matchRate, a.matchRate == null ? 0 : a.matchRate);
        };
        rush.sort(cmp); stable.sort(cmp); safe.sort(cmp);
        Map<String, List<R>> result = new HashMap<>();
        result.put("rush", rush.stream().limit(RUSH).collect(Collectors.toList()));
        result.put("stable", stable.stream().limit(STABLE).collect(Collectors.toList()));
        result.put("safe", safe.stream().limit(SAFE).collect(Collectors.toList()));
        log.info("推荐完成: rush={}, stable={}, safe={}", result.get("rush").size(), result.get("stable").size(), result.get("safe").size());
        return result;
    }

    private R buildR(AdmissionData d, University u) {
        R r = new R();
        r.schoolId = d.getSchoolId();
        r.minScore = d.getMinScore(); r.avgScore = d.getAverageScore();
        r.minRank = d.getMinSection(); r.batch = d.getBatchName(); r.year = d.getYear();
        if (u != null) {
            r.schoolName = u.getName(); r.provinceName = u.getProvinceName();
            r.cityName = u.getCityName(); r.levelName = u.getLevelName();
            r.natureName = u.getNatureName(); r.schoolType = u.getSchoolType();
            r.belong = u.getBelong(); r.logoUrl = u.getLogoUrl();
            r.dualClassName = u.getDualClassName();
            r.f985 = u.getF985(); r.f211 = u.getF211();
        } else {
            r.schoolName = d.getSchoolId();
        }
        return r;
    }

    // ── 方案管理 ──
    public boolean savePlan(VolunteerPlan p) {
        p.setUpdatedAt(LocalDateTime.now());
        if (p.getCreatedAt() == null) p.setCreatedAt(LocalDateTime.now());
        if (p.getStatus() == null) p.setStatus(0);
        if (p.getDeleted() == null) p.setDeleted(0);
        return p.getId() != null ? planMapper.updateById(p) > 0 : planMapper.insert(p) > 0;
    }

    public List<VolunteerPlan> listPlans(Long uid) {
        return planMapper.selectList(new LambdaQueryWrapper<VolunteerPlan>()
            .eq(VolunteerPlan::getUserId, uid).eq(VolunteerPlan::getDeleted, 0)
            .orderByDesc(VolunteerPlan::getCreatedAt));
    }
}
