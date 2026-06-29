-- ============================================
-- 黑马智能宠物生活馆 - 数据库初始化脚本
-- 数据库：pet_lifespan
-- 字符集：utf8mb4
-- 说明：执行前请先创建数据库 pet_lifespan
-- ============================================

-- 创建数据库（如未创建）
-- CREATE DATABASE IF NOT EXISTS pet_lifespan DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- USE pet_lifespan;

-- ============================================
-- 1. 管理员表（admin）
-- ============================================
DROP TABLE IF EXISTS `admin`;
CREATE TABLE `admin` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '管理员ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码（BCrypt加密）',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `role` VARCHAR(20) NOT NULL DEFAULT 'ADMIN' COMMENT '角色：ADMIN-超级管理员，OPERATOR-运营人员',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_role` (`role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员表';

-- 初始管理员账号：admin / 123456（BCrypt加密）
INSERT INTO `admin` (`username`, `password`, `real_name`, `role`) VALUES
('admin', '$2b$10$S9yXuhNpWNTG/G3HYk6KH.EbDUrinWlq1FmFsRGY9bnoMbDrh7v4S', '超级管理员', 'ADMIN');

-- ============================================
-- 2. 会员表（member）
-- ============================================
DROP TABLE IF EXISTS `member`;
CREATE TABLE `member` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '会员ID',
    `openid` VARCHAR(64) DEFAULT NULL COMMENT '微信OpenID',
    `unionid` VARCHAR(64) DEFAULT NULL COMMENT '微信UnionID',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `password` VARCHAR(255) DEFAULT NULL COMMENT '密码（默认等于手机号）',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `gender` TINYINT DEFAULT 0 COMMENT '性别：0-未知，1-男，2-女',
    `birthday` DATE DEFAULT NULL COMMENT '生日',
    `level` VARCHAR(20) NOT NULL DEFAULT 'NORMAL' COMMENT '会员等级：NORMAL-普通，SILVER-银卡，GOLD-金卡，DIAMOND-钻石',
    `points` INT NOT NULL DEFAULT 0 COMMENT '积分',
    `balance` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '账户余额',
    `total_consumption` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '累计消费金额',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_openid` (`openid`),
    KEY `idx_phone` (`phone`),
    KEY `idx_level` (`level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员表';

-- ============================================
-- 3. 宠物档案表（pet_info）
-- ============================================
DROP TABLE IF EXISTS `pet_info`;
CREATE TABLE `pet_info` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '宠物ID',
    `member_id` BIGINT NOT NULL COMMENT '所属会员ID',
    `name` VARCHAR(50) NOT NULL COMMENT '宠物名称',
    `species` VARCHAR(20) NOT NULL COMMENT '物种：DOG-狗，CAT-猫，OTHER-其他',
    `breed` VARCHAR(50) DEFAULT NULL COMMENT '品种',
    `gender` TINYINT DEFAULT 0 COMMENT '性别：0-未知，1-公，2-母',
    `birthday` DATE DEFAULT NULL COMMENT '出生日期',
    `weight` DECIMAL(5,2) DEFAULT NULL COMMENT '体重(kg)',
    `color` VARCHAR(30) DEFAULT NULL COMMENT '毛色',
    `photo` VARCHAR(255) DEFAULT NULL COMMENT '照片URL',
    `is_sterilized` TINYINT DEFAULT 0 COMMENT '是否绝育：0-否，1-是',
    `medical_history` TEXT COMMENT '病史',
    `allergies` VARCHAR(500) DEFAULT NULL COMMENT '过敏史',
    `chip_id` VARCHAR(50) DEFAULT NULL COMMENT '芯片ID',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-在店，2-寄养中，3-离店',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_member_id` (`member_id`),
    KEY `idx_species` (`species`),
    KEY `idx_breed` (`breed`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='宠物档案表';

-- ============================================
-- 4. 寄养床位表（foster_bed）
-- ============================================
DROP TABLE IF EXISTS `foster_bed`;
CREATE TABLE `foster_bed` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '床位ID',
    `bed_no` VARCHAR(20) NOT NULL COMMENT '床位编号',
    `name` VARCHAR(50) DEFAULT NULL COMMENT '床位名称',
    `type` VARCHAR(20) NOT NULL COMMENT '床位类型：SMALL-小型，MEDIUM-中型，LARGE-大型',
    `price_per_day` DECIMAL(10,2) NOT NULL COMMENT '每日价格',
    `size_desc` VARCHAR(100) DEFAULT NULL COMMENT '尺寸描述',
    `facilities` VARCHAR(500) DEFAULT NULL COMMENT '设施描述',
    `status` VARCHAR(20) NOT NULL DEFAULT 'IDLE' COMMENT '状态：IDLE-空闲，OCCUPIED-占用，MAINTENANCE-维护',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_bed_no` (`bed_no`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='寄养床位表';

-- ============================================
-- 5. 服务项目表（service_item）
-- ============================================
DROP TABLE IF EXISTS `service_item`;
CREATE TABLE `service_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '服务项目ID',
    `name` VARCHAR(100) NOT NULL COMMENT '服务名称',
    `category` VARCHAR(20) NOT NULL COMMENT '服务类别：WASH-洗护，BEAUTY-美容，MEDICAL-诊疗',
    `price` DECIMAL(10,2) NOT NULL COMMENT '价格',
    `duration` INT NOT NULL COMMENT '服务时长(分钟)',
    `description` TEXT COMMENT '服务描述',
    `image` VARCHAR(255) DEFAULT NULL COMMENT '服务图片URL',
    `notice` VARCHAR(500) DEFAULT NULL COMMENT '注意事项',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-下架，1-上架',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_category` (`category`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='服务项目表';

-- ============================================
-- 6. 服务订单表（service_order）
-- ============================================
DROP TABLE IF EXISTS `service_order`;
CREATE TABLE `service_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    `order_no` VARCHAR(32) NOT NULL COMMENT '订单编号',
    `member_id` BIGINT NOT NULL COMMENT '会员ID',
    `pet_id` BIGINT NOT NULL COMMENT '宠物ID',
    `service_item_id` BIGINT NOT NULL COMMENT '服务项目ID',
    `service_name` VARCHAR(100) NOT NULL COMMENT '服务名称（冗余）',
    `category` VARCHAR(20) NOT NULL COMMENT '服务类别',
    `appointment_time` DATETIME NOT NULL COMMENT '预约时间',
    `price` DECIMAL(10,2) NOT NULL COMMENT '服务价格',
    `actual_amount` DECIMAL(10,2) NOT NULL COMMENT '实付金额',
    `payment_method` VARCHAR(20) DEFAULT NULL COMMENT '支付方式：WECHAT-微信，BALANCE-余额，CASH-现金',
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING-待确认，CONFIRMED-已确认，IN_PROGRESS-服务中，COMPLETED-已完成，CANCELLED-已取消',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `cancel_reason` VARCHAR(500) DEFAULT NULL COMMENT '取消原因',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `complete_time` DATETIME DEFAULT NULL COMMENT '完成时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_member_id` (`member_id`),
    KEY `idx_pet_id` (`pet_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='服务订单表';

-- ============================================
-- 7. 寄养订单表（foster_order）
-- ============================================
DROP TABLE IF EXISTS `foster_order`;
CREATE TABLE `foster_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    `order_no` VARCHAR(32) NOT NULL COMMENT '订单编号',
    `member_id` BIGINT NOT NULL COMMENT '会员ID',
    `pet_id` BIGINT NOT NULL COMMENT '宠物ID',
    `bed_id` BIGINT NOT NULL COMMENT '床位ID',
    `check_in_time` DATETIME NOT NULL COMMENT '入住时间',
    `check_out_time` DATETIME NOT NULL COMMENT '预计退房时间',
    `actual_check_out_time` DATETIME DEFAULT NULL COMMENT '实际退房时间',
    `days` INT NOT NULL COMMENT '寄养天数',
    `price_per_day` DECIMAL(10,2) NOT NULL COMMENT '每日价格',
    `total_amount` DECIMAL(10,2) NOT NULL COMMENT '总金额',
    `actual_amount` DECIMAL(10,2) NOT NULL COMMENT '实付金额',
    `payment_method` VARCHAR(20) DEFAULT NULL COMMENT '支付方式',
    `special_requirements` VARCHAR(1000) DEFAULT NULL COMMENT '特殊要求',
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING-待确认，CONFIRMED-已确认，CHECKED_IN-已入住，CHECKED_OUT-已退房，CANCELLED-已取消',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `cancel_reason` VARCHAR(500) DEFAULT NULL COMMENT '取消原因',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_member_id` (`member_id`),
    KEY `idx_bed_id` (`bed_id`),
    KEY `idx_status` (`status`),
    KEY `idx_check_in` (`check_in_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='寄养订单表';

-- ============================================
-- 8. 商品表（goods）
-- ============================================
DROP TABLE IF EXISTS `goods`;
CREATE TABLE `goods` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '商品ID',
    `name` VARCHAR(200) NOT NULL COMMENT '商品名称',
    `category_id` BIGINT DEFAULT NULL COMMENT '分类ID',
    `category_name` VARCHAR(50) DEFAULT NULL COMMENT '分类名称',
    `brand` VARCHAR(100) DEFAULT NULL COMMENT '品牌',
    `price` DECIMAL(10,2) NOT NULL COMMENT '单价',
    `original_price` DECIMAL(10,2) DEFAULT NULL COMMENT '原价',
    `stock` INT NOT NULL DEFAULT 0 COMMENT '库存',
    `sales` INT NOT NULL DEFAULT 0 COMMENT '销量',
    `description` TEXT COMMENT '商品描述',
    `main_image` VARCHAR(255) DEFAULT NULL COMMENT '主图URL',
    `detail_images` TEXT COMMENT '详情图URL列表（JSON数组）',
    `specifications` TEXT COMMENT '规格参数（JSON）',
    `is_recommend` TINYINT DEFAULT 0 COMMENT '是否推荐：0-否，1-是',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-下架，1-上架',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_status` (`status`),
    KEY `idx_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';

-- ============================================
-- 9. 商品订单表（goods_order）
-- ============================================
DROP TABLE IF EXISTS `goods_order`;
CREATE TABLE `goods_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    `order_no` VARCHAR(32) NOT NULL COMMENT '订单编号',
    `member_id` BIGINT NOT NULL COMMENT '会员ID',
    `total_amount` DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    `actual_amount` DECIMAL(10,2) NOT NULL COMMENT '实付金额',
    `discount_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠金额',
    `payment_method` VARCHAR(20) DEFAULT NULL COMMENT '支付方式',
    `delivery_address` VARCHAR(500) DEFAULT NULL COMMENT '收货地址',
    `delivery_name` VARCHAR(50) DEFAULT NULL COMMENT '收货人',
    `delivery_phone` VARCHAR(20) DEFAULT NULL COMMENT '收货人电话',
    `express_company` VARCHAR(50) DEFAULT NULL COMMENT '快递公司',
    `express_no` VARCHAR(50) DEFAULT NULL COMMENT '快递单号',
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING-待支付，PAID-已支付，DELIVERED-已发货，RECEIVED-已收货，COMPLETED-已完成，CANCELLED-已取消，REFUNDING-退款中，REFUNDED-已退款',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `cancel_reason` VARCHAR(500) DEFAULT NULL COMMENT '取消原因',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `deliver_time` DATETIME DEFAULT NULL COMMENT '发货时间',
    `receive_time` DATETIME DEFAULT NULL COMMENT '收货时间',
    `complete_time` DATETIME DEFAULT NULL COMMENT '完成时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_member_id` (`member_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品订单表';

-- ============================================
-- 10. 商品订单明细表（goods_order_item）
-- ============================================
DROP TABLE IF EXISTS `goods_order_item`;
CREATE TABLE `goods_order_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '明细ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `order_no` VARCHAR(32) NOT NULL COMMENT '订单编号',
    `goods_id` BIGINT NOT NULL COMMENT '商品ID',
    `goods_name` VARCHAR(200) NOT NULL COMMENT '商品名称',
    `goods_image` VARCHAR(255) DEFAULT NULL COMMENT '商品图片',
    `price` DECIMAL(10,2) NOT NULL COMMENT '单价',
    `quantity` INT NOT NULL COMMENT '数量',
    `subtotal` DECIMAL(10,2) NOT NULL COMMENT '小计',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_goods_id` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品订单明细表';

-- ============================================
-- 11. 健康报告表（health_report）
-- ============================================
DROP TABLE IF EXISTS `health_report`;
CREATE TABLE `health_report` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '报告ID',
    `pet_id` BIGINT NOT NULL COMMENT '宠物ID',
    `member_id` BIGINT NOT NULL COMMENT '会员ID',
    `report_type` VARCHAR(20) NOT NULL COMMENT '报告类型：CHECKUP-体检，VACCINE-疫苗，CARE-养护方案，OTHER-其他',
    `title` VARCHAR(200) NOT NULL COMMENT '报告标题',
    `content` LONGTEXT COMMENT '报告内容',
    `file_url` VARCHAR(255) DEFAULT NULL COMMENT '报告文件URL',
    `doctor_name` VARCHAR(50) DEFAULT NULL COMMENT '检查医生/人员',
    `check_date` DATE NOT NULL COMMENT '检查日期',
    `weight` DECIMAL(5,2) DEFAULT NULL COMMENT '体重(kg)',
    `temperature` DECIMAL(4,1) DEFAULT NULL COMMENT '体温(℃)',
    `vital_signs` TEXT COMMENT '生命体征（JSON）',
    `diagnosis` TEXT COMMENT '诊断结果',
    `suggestion` TEXT COMMENT '建议/养护方案',
    `next_check_date` DATE DEFAULT NULL COMMENT '下次检查日期',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_pet_id` (`pet_id`),
    KEY `idx_member_id` (`member_id`),
    KEY `idx_check_date` (`check_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='健康报告表';

-- ============================================
-- 12. 知识库文档表（knowledge_doc）
-- ============================================
DROP TABLE IF EXISTS `knowledge_doc`;
CREATE TABLE `knowledge_doc` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '文档ID',
    `title` VARCHAR(200) NOT NULL COMMENT '文档标题',
    `category` VARCHAR(50) NOT NULL COMMENT '分类：BREED_CARE-品种养护，GROOMING-洗护规范，FOSTER-寄养指南，HEALTH-健康科普，NUTRITION-喂养营养，OTHER-其他',
    `file_name` VARCHAR(255) NOT NULL COMMENT '原始文件名',
    `file_path` VARCHAR(500) NOT NULL COMMENT '文件存储路径',
    `file_size` BIGINT DEFAULT NULL COMMENT '文件大小(字节)',
    `file_type` VARCHAR(20) DEFAULT NULL COMMENT '文件类型：txt, pdf, docx',
    `content_summary` VARCHAR(500) DEFAULT NULL COMMENT '内容摘要',
    `vector_status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '向量化状态：PENDING-待处理，PROCESSING-处理中，COMPLETED-已完成，FAILED-失败',
    `chunk_count` INT DEFAULT 0 COMMENT '分块数量',
    `vector_count` INT DEFAULT 0 COMMENT '向量数量',
    `uploader_id` BIGINT NOT NULL COMMENT '上传者ID',
    `upload_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    `last_vector_time` DATETIME DEFAULT NULL COMMENT '最后向量化时间',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_category` (`category`),
    KEY `idx_vector_status` (`vector_status`),
    KEY `idx_uploader_id` (`uploader_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='知识库文档表';

-- ============================================
-- 13. AI对话记忆表（chat_memory）
-- ============================================
DROP TABLE IF EXISTS `chat_memory`;
CREATE TABLE `chat_memory` (
    `id` VARCHAR(36) NOT NULL COMMENT '消息ID',
    `conversation_id` VARCHAR(36) NOT NULL COMMENT '会话ID',
    `content` TEXT COMMENT '消息内容（JSON）',
    `metadata` TEXT COMMENT '元数据（JSON）',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_conversation_id` (`conversation_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI对话记忆表';

-- ============================================
-- 初始化完成
-- ============================================
-- 提示：初始管理员账号 admin / 123456
-- 请登录后立即修改密码
-- ============================================