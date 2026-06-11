-- 高考志愿咨询系统 数据库初始化脚本
-- 编码: utf8mb4 | 引擎: InnoDB
-- 包含 8 张表 + 唯一约束 + 31 省种子数据

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- 1. provinces 省份表
-- ============================================================
DROP TABLE IF EXISTS `provinces`;
CREATE TABLE `provinces` (
    `id` INT NOT NULL COMMENT '省份ID（与掌上高考一致）',
    `name` VARCHAR(32) NOT NULL COMMENT '省份名称',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `provinces` (`id`, `name`) VALUES
(11, '北京'), (12, '天津'), (13, '河北'), (14, '山西'), (15, '内蒙古'),
(21, '辽宁'), (22, '吉林'), (23, '黑龙江'), (31, '上海'), (32, '江苏'),
(33, '浙江'), (34, '安徽'), (35, '福建'), (36, '江西'), (37, '山东'),
(41, '河南'), (42, '湖北'), (43, '湖南'), (44, '广东'), (45, '广西'),
(46, '海南'), (50, '重庆'), (51, '四川'), (52, '贵州'), (53, '云南'),
(54, '西藏'), (61, '陕西'), (62, '甘肃'), (63, '青海'), (64, '宁夏'),
(65, '新疆');

-- ============================================================
-- 2. universities 大学信息表
-- ============================================================
DROP TABLE IF EXISTS `universities`;
CREATE TABLE `universities` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `school_id` VARCHAR(32) NOT NULL COMMENT '掌上高考学校ID',
    `name` VARCHAR(128) NOT NULL COMMENT '学校名称',
    `province_id` INT DEFAULT NULL COMMENT '所在省份ID',
    `province_name` VARCHAR(32) DEFAULT NULL COMMENT '所在省份名称',
    `city_name` VARCHAR(64) DEFAULT NULL COMMENT '所在城市',
    `school_type` VARCHAR(32) DEFAULT NULL COMMENT '学校类型',
    `nature_name` VARCHAR(32) DEFAULT NULL COMMENT '办学性质（公办/民办/独立学院/中外合作）',
    `level_name` VARCHAR(64) DEFAULT NULL COMMENT '学校层次',
    `dual_class_name` VARCHAR(64) DEFAULT NULL COMMENT '双一流建设情况',
    `belong` VARCHAR(128) DEFAULT NULL COMMENT '主管部门',
    `f985` TINYINT DEFAULT 0 COMMENT '是否985',
    `f211` TINYINT DEFAULT 0 COMMENT '是否211',
    `logo_url` VARCHAR(256) DEFAULT NULL COMMENT 'Logo URL',
    `website` VARCHAR(256) DEFAULT NULL COMMENT '学校官网',
    `address` VARCHAR(256) DEFAULT NULL COMMENT '学校地址',
    `description` TEXT DEFAULT NULL COMMENT '学校简介',
    `view_count` INT DEFAULT 0 COMMENT '浏览量',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_school_id` (`school_id`),
    KEY `idx_province_id` (`province_id`),
    KEY `idx_f985` (`f985`),
    KEY `idx_f211` (`f211`),
    KEY `idx_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 3. admission_data 录取数据表（每校每省每年一条）
-- ============================================================
DROP TABLE IF EXISTS `admission_data`;
CREATE TABLE `admission_data` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `school_id` VARCHAR(32) NOT NULL COMMENT '学校ID',
    `year` INT NOT NULL COMMENT '年份',
    `province_id` INT NOT NULL COMMENT '录取省份ID',
    `province_name` VARCHAR(32) DEFAULT NULL COMMENT '录取省份名称',
    `batch_name` VARCHAR(64) DEFAULT NULL COMMENT '录取批次',
    `zslx_name` VARCHAR(64) DEFAULT NULL COMMENT '录取类型',
    `type` VARCHAR(16) DEFAULT NULL COMMENT '科类',
    `min_score` INT DEFAULT NULL COMMENT '最低分',
    `max_score` INT DEFAULT NULL COMMENT '最高分',
    `average_score` INT DEFAULT NULL COMMENT '平均分',
    `min_section` INT DEFAULT NULL COMMENT '最低位次（NULL=该省API未返回位次）',
    `lq_num` VARCHAR(16) DEFAULT NULL COMMENT '录取人数',
    `major_type` VARCHAR(32) DEFAULT NULL COMMENT '招生类型',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_adm` (`school_id`, `year`, `province_id`, `batch_name`(64)),
    KEY `idx_school_year_province` (`school_id`, `year`, `province_id`),
    KEY `idx_province_year_type` (`province_id`, `year`, `type`),
    KEY `idx_min_section` (`min_section`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 4. major_scores 专业录取分数线表（每个专业一条）
-- ============================================================
DROP TABLE IF EXISTS `major_scores`;
CREATE TABLE `major_scores` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `school_id` VARCHAR(32) NOT NULL COMMENT '学校ID',
    `year` INT NOT NULL COMMENT '年份',
    `province_id` INT NOT NULL COMMENT '省份ID',
    `sp_name` VARCHAR(512) DEFAULT NULL COMMENT '专业名称',
    `sg_name` VARCHAR(512) DEFAULT NULL COMMENT '专业组名称',
    `sg_info` VARCHAR(512) DEFAULT NULL COMMENT '选科要求',
    `level1_name` VARCHAR(256) DEFAULT NULL COMMENT '一级学科类别',
    `level2_name` VARCHAR(256) DEFAULT NULL COMMENT '二级学科类别',
    `level3_name` VARCHAR(256) DEFAULT NULL COMMENT '三级学科类别',
    `local_batch_name` VARCHAR(64) DEFAULT NULL COMMENT '招生批次',
    `zslx_name` VARCHAR(64) DEFAULT NULL COMMENT '录取类型',
    `type` VARCHAR(16) DEFAULT NULL COMMENT '科类',
    `min_score` INT DEFAULT NULL COMMENT '最低分',
    `max_score` INT DEFAULT NULL COMMENT '最高分',
    `average_score` INT DEFAULT NULL COMMENT '平均分',
    `min_section` INT DEFAULT NULL COMMENT '最低位次',
    `lq_num` VARCHAR(16) DEFAULT NULL COMMENT '录取人数',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_major` (`school_id`, `year`, `province_id`, `sp_name`(50), `local_batch_name`(20), `zslx_name`(20)),
    KEY `idx_school_year_province` (`school_id`, `year`, `province_id`),
    KEY `idx_sp_name` (`sp_name`(50))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 5. score_lines 省控线表
-- ============================================================
DROP TABLE IF EXISTS `score_lines`;
CREATE TABLE `score_lines` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `year` INT NOT NULL COMMENT '年份',
    `province_id` INT NOT NULL COMMENT '省份ID',
    `province_name` VARCHAR(32) DEFAULT NULL COMMENT '省份名称',
    `type` VARCHAR(16) DEFAULT NULL COMMENT '科类',
    `batch_name` VARCHAR(64) DEFAULT NULL COMMENT '批次',
    `score_line` INT DEFAULT NULL COMMENT '分数线',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_year_province_type` (`year`, `province_id`, `type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 6. users 用户表
-- ============================================================
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `openid` VARCHAR(128) DEFAULT NULL COMMENT '微信OpenID',
    `phone` VARCHAR(16) DEFAULT NULL COMMENT '手机号',
    `nickname` VARCHAR(64) DEFAULT NULL COMMENT '昵称',
    `avatar` VARCHAR(256) DEFAULT NULL COMMENT '头像URL',
    `province_id` INT DEFAULT NULL COMMENT '所在省份',
    `role` VARCHAR(16) DEFAULT 'user' COMMENT '角色（user/vip/admin）',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_openid` (`openid`),
    KEY `idx_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 7. user_favorites 用户收藏表
-- ============================================================
DROP TABLE IF EXISTS `user_favorites`;
CREATE TABLE `user_favorites` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `school_id` VARCHAR(32) DEFAULT NULL COMMENT '学校ID',
    `type` VARCHAR(16) DEFAULT 'school' COMMENT '收藏类型（school/major）',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 8. volunteer_plans 志愿方案表
-- ============================================================
DROP TABLE IF EXISTS `volunteer_plans`;
CREATE TABLE `volunteer_plans` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `title` VARCHAR(128) DEFAULT NULL COMMENT '方案名称',
    `province_id` INT DEFAULT NULL COMMENT '考生省份',
    `score` INT DEFAULT NULL COMMENT '高考分数',
    `section` INT DEFAULT NULL COMMENT '位次',
    `type` VARCHAR(16) DEFAULT NULL COMMENT '科类',
    `year` INT DEFAULT NULL COMMENT '高考年份',
    `plan_data` JSON DEFAULT NULL COMMENT '志愿方案数据',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

SET FOREIGN_KEY_CHECKS = 1;
