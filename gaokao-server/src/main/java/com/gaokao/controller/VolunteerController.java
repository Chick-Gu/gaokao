package com.gaokao.controller;

import com.gaokao.common.Result;
import com.gaokao.entity.VolunteerPlan;
import com.gaokao.service.VolunteerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/volunteer")
@RequiredArgsConstructor
public class VolunteerController {

    private final VolunteerService volunteerService;

    @PostMapping("/recommend")
    public Result<Map<String, List<VolunteerService.R>>> recommend(@RequestBody Req req) {
        log.info("推荐请求: province={}, type={}, section={}", req.provinceId, req.type, req.section);
        return Result.success(volunteerService.recommend(
            req.provinceId, req.type, req.score, req.section, req.year));
    }

    @PostMapping("/plan")
    public Result<Boolean> savePlan(@RequestBody VolunteerPlan plan) {
        return Result.success(volunteerService.savePlan(plan));
    }

    @GetMapping("/plans")
    public Result<List<VolunteerPlan>> listPlans(@RequestParam Long userId) {
        return Result.success(volunteerService.listPlans(userId));
    }

    public static class Req {
        public String provinceId;
        public String type;
        public Integer score;
        public Integer section;
        public Integer year;
        public String getProvinceId() { return provinceId; }
        public String getType() { return type; }
        public Integer getScore() { return score; }
        public Integer getSection() { return section; }
        public Integer getYear() { return year; }
    }
}
