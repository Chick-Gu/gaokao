package com.gaokao.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.gaokao.common.PageResult;
import com.gaokao.common.Result;
import com.gaokao.entity.University;
import com.gaokao.service.UniversityService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/university")
@RequiredArgsConstructor
public class UniversityController {

    private final UniversityService universityService;

    @GetMapping("/list")
    public Result<PageResult<University>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String nature) {
        IPage<University> p = universityService.listUniversities(page, size, province, level, nature);
        return Result.success(new PageResult<>(p.getTotal(), p.getRecords(), p.getCurrent(), p.getSize()));
    }

    @GetMapping("/search")
    public Result<PageResult<University>> search(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name) {
        IPage<University> p = universityService.searchByName(page, size, name);
        return Result.success(new PageResult<>(p.getTotal(), p.getRecords(), p.getCurrent(), p.getSize()));
    }

    @GetMapping("/{schoolId}")
    public Result<University> detail(@PathVariable String schoolId) {
        University u = universityService.getBySchoolId(schoolId);
        if (u == null) return Result.error("院校不存在");
        return Result.success(u);
    }
}
