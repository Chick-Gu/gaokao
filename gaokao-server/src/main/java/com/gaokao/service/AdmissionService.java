package com.gaokao.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gaokao.entity.AdmissionData;
import com.gaokao.mapper.AdmissionDataMapper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AdmissionService extends ServiceImpl<AdmissionDataMapper, AdmissionData> {

    public List<AdmissionData> bySchool(String schoolId, Integer provinceId, Integer year) {
        LambdaQueryWrapper<AdmissionData> w = new LambdaQueryWrapper<>();
        w.eq(AdmissionData::getSchoolId, schoolId);
        if (provinceId != null) w.eq(AdmissionData::getProvinceId, provinceId);
        if (year != null) w.eq(AdmissionData::getYear, year);
        w.orderByDesc(AdmissionData::getYear);
        return list(w);
    }
}
