package com.gaokao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("universities")
public class University implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String schoolId;
    private String name;
    private Integer provinceId;
    private String provinceName;
    private String cityName;
    private String schoolType;
    private String natureName;
    private String levelName;
    private String dualClassName;
    private String belong;
    private Integer f985;
    private Integer f211;
    private String logoUrl;
    private String website;
    private String address;
    private String description;
    private Integer viewCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
