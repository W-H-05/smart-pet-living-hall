-- 为现有商品和服务添加图片URL
USE `pet_lifespan`;

-- 更新商品图片（使用网络图片）
UPDATE `goods` SET `main_image` = 'https://img95.699pic.com/photo/50046/5562.jpg_wh860.jpg' WHERE `name` LIKE '%狗粮%' AND `main_image` IS NULL LIMIT 1;
UPDATE `goods` SET `main_image` = 'https://img95.699pic.com/photo/50080/8734.jpg_wh860.jpg' WHERE `name` LIKE '%猫粮%' AND `main_image` IS NULL LIMIT 1;
UPDATE `goods` SET `main_image` = 'https://img95.699pic.com/photo/50045/8288.jpg_wh860.jpg' WHERE `name` LIKE '%零食%' AND `main_image` IS NULL LIMIT 1;
UPDATE `goods` SET `main_image` = 'https://img95.699pic.com/photo/50080/8735.jpg_wh860.jpg' WHERE `name` LIKE '%猫砂%' AND `main_image` IS NULL LIMIT 1;
UPDATE `goods` SET `main_image` = 'https://img95.699pic.com/photo/50045/8289.jpg_wh860.jpg' WHERE `name` LIKE '%沐浴%' AND `main_image` IS NULL LIMIT 1;
UPDATE `goods` SET `main_image` = 'https://img95.699pic.com/photo/50045/8290.jpg_wh860.jpg' WHERE `name` LIKE '%牵引%' AND `main_image` IS NULL LIMIT 1;
UPDATE `goods` SET `main_image` = 'https://img95.699pic.com/photo/50080/8736.jpg_wh860.jpg' WHERE `name` LIKE '%窝%' AND `main_image` IS NULL LIMIT 1;
UPDATE `goods` SET `main_image` = 'https://img95.699pic.com/photo/50045/8291.jpg_wh860.jpg' WHERE `name` LIKE '%玩具%' AND `main_image` IS NULL LIMIT 1;
UPDATE `goods` SET `main_image` = 'https://img95.699pic.com/photo/50080/8737.jpg_wh860.jpg' WHERE `name` LIKE '%喂食%' AND `main_image` IS NULL LIMIT 1;
UPDATE `goods` SET `main_image` = 'https://img95.699pic.com/photo/50045/8292.jpg_wh860.jpg' WHERE `name` LIKE '%营养%' AND `main_image` IS NULL LIMIT 1;

-- 为所有未设置图片的商品设置默认图片
UPDATE `goods` SET `main_image` = 'https://img95.699pic.com/photo/50046/5562.jpg_wh860.jpg' WHERE `main_image` IS NULL OR `main_image` = '';

-- 更新服务项目图片
UPDATE `service_item` SET `image` = 'https://img95.699pic.com/photo/50045/5562.jpg_wh860.jpg' WHERE `category` = 'WASH' AND (`image` IS NULL OR `image` = '');
UPDATE `service_item` SET `image` = 'https://img95.699pic.com/photo/50045/5563.jpg_wh860.jpg' WHERE `category` = 'BEAUTY' AND (`image` IS NULL OR `image` = '');
UPDATE `service_item` SET `image` = 'https://img95.699pic.com/photo/50080/8734.jpg_wh860.jpg' WHERE `category` = 'MEDICAL' AND (`image` IS NULL OR `image` = '');
UPDATE `service_item` SET `image` = 'https://img95.699pic.com/photo/50046/5564.jpg_wh860.jpg' WHERE `category` = 'FOSTER' AND (`image` IS NULL OR `image` = '');
UPDATE `service_item` SET `image` = 'https://img95.699pic.com/photo/50080/8735.jpg_wh860.jpg' WHERE `category` = 'TRAINING' AND (`image` IS NULL OR `image` = '');

-- 为所有未设置图片的服务设置默认图片
UPDATE `service_item` SET `image` = 'https://img95.699pic.com/photo/50045/5562.jpg_wh860.jpg' WHERE `image` IS NULL OR `image` = '';
