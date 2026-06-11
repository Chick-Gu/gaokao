package com.gaokao.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gaokao.common.Result;
import com.gaokao.entity.University;
import com.gaokao.mapper.UniversityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/major")
@RequiredArgsConstructor
public class MajorController {

    private final JdbcTemplate jdbc;
    private final UniversityMapper uniMapper;

    @GetMapping("/search")
    public Result<Map<String, Object>> search(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer minScore,
            @RequestParam(required = false) Integer maxScore,
            @RequestParam(required = false) Integer minRank,
            @RequestParam(required = false) Integer maxRank) {

        Map<String, Integer> provMap = Map.ofEntries(
            Map.entry("北京",11),Map.entry("天津",12),Map.entry("河北",13),Map.entry("山西",14),
            Map.entry("内蒙古",15),Map.entry("辽宁",21),Map.entry("吉林",22),Map.entry("黑龙江",23),
            Map.entry("上海",31),Map.entry("江苏",32),Map.entry("浙江",33),Map.entry("安徽",34),
            Map.entry("福建",35),Map.entry("江西",36),Map.entry("山东",37),Map.entry("河南",41),
            Map.entry("湖北",42),Map.entry("湖南",43),Map.entry("广东",44),Map.entry("广西",45),
            Map.entry("海南",46),Map.entry("重庆",50),Map.entry("四川",51),Map.entry("贵州",52),
            Map.entry("云南",53),Map.entry("西藏",54),Map.entry("陕西",61),Map.entry("甘肃",62),
            Map.entry("青海",63),Map.entry("宁夏",64),Map.entry("新疆",65)
        );

        StringBuilder where = new StringBuilder("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isEmpty()) { where.append("AND m.sp_name LIKE ? "); params.add("%"+keyword+"%"); }
        if (province != null && !province.isEmpty() && provMap.containsKey(province)) { where.append("AND m.province_id=? "); params.add(provMap.get(province)); }
        if (year != null) { where.append("AND m.year=? "); params.add(year); }
        if (minScore != null) { where.append("AND m.min_score>=? "); params.add(minScore); }
        if (maxScore != null) { where.append("AND m.min_score<=? "); params.add(maxScore); }
        if (minRank != null) { where.append("AND m.min_section>=? "); params.add(minRank); }
        if (maxRank != null) { where.append("AND m.min_section<=? "); params.add(maxRank); }

        String countSql = "SELECT COUNT(*) FROM major_scores m " + where;
        Long total = jdbc.queryForObject(countSql, Long.class, params.toArray());

        String sql = "SELECT m.school_id, m.sp_name, m.min_score, m.max_score, m.average_score, " +
            "m.min_section, m.year, m.province_id, m.local_batch_name, m.level1_name " +
            "FROM major_scores m " + where + "ORDER BY m.min_score DESC LIMIT ? OFFSET ?";
        List<Object> queryParams = new ArrayList<>(params);
        queryParams.add(size); queryParams.add((page-1)*size);
        List<Map<String, Object>> rows = jdbc.queryForList(sql, queryParams.toArray());

        Set<String> ids = new HashSet<>();
        for (var r : rows) ids.add((String)r.get("school_id"));
        Map<String, String> names = new HashMap<>();
        if (!ids.isEmpty()) {
            uniMapper.selectList(new LambdaQueryWrapper<University>().in(University::getSchoolId, ids))
                .forEach(u -> names.put(u.getSchoolId(), u.getName()));
        }
        for (var r : rows) r.put("universityName", names.getOrDefault(r.get("school_id"), r.get("school_id").toString()));

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("list", rows); data.put("total", total != null ? total : 0);
        return Result.success(data);
    }

    // 按学校查专业
    @GetMapping("/bySchool")
    public Result<List<Map<String, Object>>> bySchool(
            @RequestParam String schoolId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer provinceId) {
        StringBuilder where = new StringBuilder("WHERE m.school_id=? ");
        List<Object> params = new ArrayList<>();
        params.add(schoolId);
        if (year != null) { where.append("AND m.year=? "); params.add(year); }
        if (provinceId != null) { where.append("AND m.province_id=? "); params.add(provinceId); }

        String sql = "SELECT m.sp_name, m.min_score, m.max_score, m.average_score, " +
            "m.min_section, m.year, m.province_id, m.local_batch_name, m.level1_name, m.level2_name " +
            "FROM major_scores m " + where + "ORDER BY m.year DESC, m.min_score DESC";
        List<Map<String, Object>> rows = jdbc.queryForList(sql, params.toArray());
        return Result.success(rows);
    }
}
