-- ============================================
-- 阶段4问题修复迁移脚本
-- 执行前请确保已连接到 pet_lifespan 数据库
-- 在MySQL命令行或Navicat中执行此脚本
-- ============================================

USE pet_lifespan;

-- 1. 修复管理员密码 (密码: 123456)
UPDATE `admin` SET `password` = '$2b$10$S9yXuhNpWNTG/G3HYk6KH.EbDUrinWlq1FmFsRGY9bnoMbDrh7v4S' WHERE `username` = 'admin';

-- 2. 修复pet_info表的status字段注释（不改数据，只改注释）
ALTER TABLE `pet_info` MODIFY COLUMN `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-在店，2-寄养中，3-离店';

-- 3. 如果admin用户不存在则创建
-- INSERT IGNORE INTO `admin` (`username`, `password`, `real_name`, `role`) VALUES
-- ('admin', '$2b$10$S9yXuhNpWNTG/G3HYk6KH.EbDUrinWlq1FmFsRGY9bnoMbDrh7v4S', '超级管理员', 'ADMIN');

-- 验证管理员账号
SELECT id, username, real_name, role, status FROM `admin`;

-- 4. 给member表添加password字段（小程序手机号登录）
ALTER TABLE `member` ADD COLUMN `password` VARCHAR(255) DEFAULT NULL COMMENT '密码（默认等于手机号）' AFTER `phone`;
