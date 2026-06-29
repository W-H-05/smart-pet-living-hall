-- 迁移脚本：为 service_order 表添加联系人和联系电话字段
-- 用于小程序端服务预约时存储联系人信息

USE `pet_lifespan`;

-- 添加联系人字段
ALTER TABLE `service_order` ADD COLUMN `contact_name` VARCHAR(50) DEFAULT NULL COMMENT '联系人姓名' AFTER `cancel_reason`;
ALTER TABLE `service_order` ADD COLUMN `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话' AFTER `contact_name`;

-- 将 pet_id 改为可空（小程序端预约时可能未选择宠物）
ALTER TABLE `service_order` MODIFY COLUMN `pet_id` BIGINT DEFAULT NULL COMMENT '宠物ID';
