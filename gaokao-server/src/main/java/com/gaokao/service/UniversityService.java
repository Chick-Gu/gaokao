package com.gaokao.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gaokao.entity.University;
import com.gaokao.mapper.UniversityMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class UniversityService extends ServiceImpl<UniversityMapper, University> {

    public IPage<University> listUniversities(int page, int size, String province, String level, String nature) {
        LambdaQueryWrapper<University> w = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(province)) w.eq(University::getProvinceName, province);
        if (StringUtils.hasText(level)) w.eq(University::getLevelName, level);
        if (StringUtils.hasText(nature)) w.eq(University::getNatureName, nature);
        if (StringUtils.hasText(province) || StringUtils.hasText(level) || StringUtils.hasText(nature)) {
            w.orderByDesc(University::getF985).orderByDesc(University::getF211);
        }
        return page(new Page<>(page, size), w);
    }

    public IPage<University> searchByName(int page, int size, String name) {
        LambdaQueryWrapper<University> w = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(name)) w.like(University::getName, name);
        return page(new Page<>(page, size), w);
    }

    public University getBySchoolId(String schoolId) {
        LambdaQueryWrapper<University> w = new LambdaQueryWrapper<>();
        w.eq(University::getSchoolId, schoolId);
        return getOne(w);
    }
}
