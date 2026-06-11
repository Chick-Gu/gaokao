package com.gaokao.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gaokao.common.Result;
import com.gaokao.entity.AdmissionData;
import com.gaokao.entity.University;
import com.gaokao.mapper.AdmissionDataMapper;
import com.gaokao.mapper.UniversityMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/admission")
@RequiredArgsConstructor
public class AdmissionController {

    private final AdmissionDataMapper admissionMapper;
    private final UniversityMapper universityMapper;

    @GetMapping("/byScore")
    public Result<Map<String, Object>> byScore(
            @RequestParam(required = false) String province,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String subject,
            @RequestParam(required = false) String universityName) {

        LambdaQueryWrapper<AdmissionData> w = new LambdaQueryWrapper<>();
        if (province != null && !province.isEmpty()) w.eq(AdmissionData::getProvinceName, province);
        if (year != null) w.eq(AdmissionData::getYear, year);
        if (subject != null && !subject.isEmpty())
            w.and(q -> q.eq(AdmissionData::getType, subject).or().isNull(AdmissionData::getType));
        w.orderByDesc(AdmissionData::getYear).orderByDesc(AdmissionData::getMinScore);

        List<AdmissionData> list = admissionMapper.selectList(w);
        Set<String> ids = list.stream().map(AdmissionData::getSchoolId).collect(Collectors.toSet());

        Map<String, University> um = new HashMap<>();
        if (!ids.isEmpty()) {
            LambdaQueryWrapper<University> uw = new LambdaQueryWrapper<>();
            uw.in(University::getSchoolId, ids);
            if (universityName != null && !universityName.isEmpty()) uw.like(University::getName, universityName);
            universityMapper.selectList(uw).forEach(u -> um.put(u.getSchoolId(), u));
        }

        if (universityName != null && !universityName.isEmpty())
            list = list.stream().filter(a -> um.containsKey(a.getSchoolId())).collect(Collectors.toList());

        List<Map<String, Object>> result = new ArrayList<>();
        for (AdmissionData a : list) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", a.getId()); item.put("schoolId", a.getSchoolId());
            item.put("year", a.getYear()); item.put("provinceName", a.getProvinceName());
            item.put("batchName", a.getBatchName()); item.put("type", a.getType());
            item.put("minScore", a.getMinScore()); item.put("maxScore", a.getMaxScore());
            item.put("avgScore", a.getAverageScore()); item.put("minRank", a.getMinSection());
            University u = um.get(a.getSchoolId());
            if (u != null) {
                item.put("universityName", u.getName()); item.put("name", u.getName());
                item.put("f985", u.getF985()); item.put("f211", u.getF211());
                item.put("levelName", u.getLevelName()); item.put("natureName", u.getNatureName());
                item.put("cityName", u.getCityName());
            }
            result.add(item);
        }
        Map<String, Object> data = new HashMap<>();
        data.put("list", result); data.put("total", result.size());
        return Result.success(data);
    }

    @GetMapping("/bySchool")
    public Result<List<AdmissionData>> bySchool(
            @RequestParam String schoolId,
            @RequestParam(required = false) Integer provinceId,
            @RequestParam(required = false) Integer year) {
        LambdaQueryWrapper<AdmissionData> w = new LambdaQueryWrapper<>();
        w.eq(AdmissionData::getSchoolId, schoolId);
        if (provinceId != null) w.eq(AdmissionData::getProvinceId, provinceId);
        if (year != null) w.eq(AdmissionData::getYear, year);
        w.orderByDesc(AdmissionData::getYear);
        return Result.success(admissionMapper.selectList(w));
    }
}
