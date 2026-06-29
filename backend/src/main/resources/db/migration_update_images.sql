-- 更新商品和服务图片为与内容相关的图片
-- 使用 loremflickr.com 按关键词返回相关图片，lock 参数确保图片固定
USE `pet_lifespan`;

-- ============================================
-- 1. 商品图片更新（按 ID 精确匹配）
-- ============================================
-- 猫粮
UPDATE `goods` SET `main_image` = 'https://loremflickr.com/600/600/cat,food?lock=101' WHERE `id` = 1;
UPDATE `goods` SET `main_image` = 'https://loremflickr.com/600/600/cat,food?lock=102' WHERE `id` = 2;
-- 狗粮
UPDATE `goods` SET `main_image` = 'https://loremflickr.com/600/600/dog,food?lock=103' WHERE `id` = 3;
UPDATE `goods` SET `main_image` = 'https://loremflickr.com/600/600/dog,food?lock=104' WHERE `id` = 4;
-- 猫砂
UPDATE `goods` SET `main_image` = 'https://loremflickr.com/600/600/cat,litter?lock=105' WHERE `id` = 5;
UPDATE `goods` SET `main_image` = 'https://loremflickr.com/600/600/cat,litter?lock=106' WHERE `id` = 6;
-- 日用品（尿垫、梳子）
UPDATE `goods` SET `main_image` = 'https://loremflickr.com/600/600/pet,pad?lock=107' WHERE `id` = 7;
UPDATE `goods` SET `main_image` = 'https://loremflickr.com/600/600/pet,brush?lock=108' WHERE `id` = 8;
-- 保健品
UPDATE `goods` SET `main_image` = 'https://loremflickr.com/600/600/pet,supplement?lock=109' WHERE `id` = 9;
UPDATE `goods` SET `main_image` = 'https://loremflickr.com/600/600/pet,medicine?lock=110' WHERE `id` = 10;
-- 出行装备
UPDATE `goods` SET `main_image` = 'https://loremflickr.com/600/600/pet,carrier?lock=111' WHERE `id` = 11;
UPDATE `goods` SET `main_image` = 'https://loremflickr.com/600/600/dog,leash?lock=112' WHERE `id` = 12;
-- 零食
UPDATE `goods` SET `main_image` = 'https://loremflickr.com/600/600/pet,snack?lock=113' WHERE `id` = 13;
UPDATE `goods` SET `main_image` = 'https://loremflickr.com/600/600/pet,snack?lock=114' WHERE `id` = 14;
-- 智能设备
UPDATE `goods` SET `main_image` = 'https://loremflickr.com/600/600/pet,water?lock=115' WHERE `id` = 15;
UPDATE `goods` SET `main_image` = 'https://loremflickr.com/600/600/pet,feeder?lock=116' WHERE `id` = 16;
-- 四季用品
UPDATE `goods` SET `main_image` = 'https://loremflickr.com/600/600/pet,bed?lock=117' WHERE `id` = 17;
UPDATE `goods` SET `main_image` = 'https://loremflickr.com/600/600/pet,bed?lock=118' WHERE `id` = 18;

-- ============================================
-- 2. 服务项目图片更新（按 ID 精确匹配）
-- ============================================
-- 洗护服务
UPDATE `service_item` SET `image` = 'https://loremflickr.com/600/600/dog,bath?lock=201' WHERE `id` = 1;
UPDATE `service_item` SET `image` = 'https://loremflickr.com/600/600/dog,bath?lock=202' WHERE `id` = 2;
UPDATE `service_item` SET `image` = 'https://loremflickr.com/600/600/dog,bath?lock=203' WHERE `id` = 3;
UPDATE `service_item` SET `image` = 'https://loremflickr.com/600/600/cat,bath?lock=204' WHERE `id` = 4;
-- 美容服务
UPDATE `service_item` SET `image` = 'https://loremflickr.com/600/600/dog,grooming?lock=205' WHERE `id` = 5;
UPDATE `service_item` SET `image` = 'https://loremflickr.com/600/600/dog,grooming?lock=206' WHERE `id` = 6;
UPDATE `service_item` SET `image` = 'https://loremflickr.com/600/600/cat,grooming?lock=207' WHERE `id` = 7;
-- 医疗服务
UPDATE `service_item` SET `image` = 'https://loremflickr.com/600/600/veterinarian?lock=208' WHERE `id` = 8;
UPDATE `service_item` SET `image` = 'https://loremflickr.com/600/600/veterinarian?lock=209' WHERE `id` = 9;
UPDATE `service_item` SET `image` = 'https://loremflickr.com/600/600/pet,vaccine?lock=210' WHERE `id` = 10;
UPDATE `service_item` SET `image` = 'https://loremflickr.com/600/600/pet,vaccine?lock=211' WHERE `id` = 11;
UPDATE `service_item` SET `image` = 'https://loremflickr.com/600/600/pet,medicine?lock=212' WHERE `id` = 12;
