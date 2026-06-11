package com.gaokao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("admission_data")
public class AdmissionData implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String schoolId;
    private Integer year;
    private Integer provinceId;
    private String provinceName;
    private String batchName;
    private String zslxName;
    private String type;
    private Integer minScore;
    private Integer maxScore;
    private Integer averageScore;
    private Integer minSection;
    private String lqNum;
    private String majorType;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
