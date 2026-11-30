-- ============================================================
-- Day5：索引、数据治理与演示数据（可重复执行）
-- ============================================================

-- 1. 索引
SET @idx_product := (SELECT COUNT(*) FROM information_schema.statistics
    WHERE table_schema = DATABASE() AND table_name = 'sys_product' AND index_name = 'idx_product_cat_status_sort');
SET @sql_product := IF(@idx_product = 0,
    'CREATE INDEX idx_product_cat_status_sort ON sys_product(category_id, product_status, sort_no)',
    'SELECT 1');
PREPARE stmt_product FROM @sql_product;
EXECUTE stmt_product;
DEALLOCATE PREPARE stmt_product;

SET @idx_article := (SELECT COUNT(*) FROM information_schema.statistics
    WHERE table_schema = DATABASE() AND table_name = 'cms_article' AND index_name = 'idx_category_status');
SET @sql_article := IF(@idx_article = 0,
    'CREATE INDEX idx_category_status ON cms_article(category_id, status, publish_time)',
    'SELECT 1');
PREPARE stmt_article FROM @sql_article;
EXECUTE stmt_article;
DEALLOCATE PREPARE stmt_article;

SET @idx_banner := (SELECT COUNT(*) FROM information_schema.statistics
    WHERE table_schema = DATABASE() AND table_name = 'cms_banner' AND index_name = 'idx_position_status_sort');
SET @sql_banner := IF(@idx_banner = 0,
    'CREATE INDEX idx_position_status_sort ON cms_banner(position, status, sort_no)',
    'SELECT 1');
PREPARE stmt_banner FROM @sql_banner;
EXECUTE stmt_banner;
DEALLOCATE PREPARE stmt_banner;

-- 2. 清理测试脏数据（产品及规格）
DELETE FROM sys_product_spec WHERE product_id IN (
    SELECT product_id FROM sys_product
    WHERE product_name IN ('111111111', '123', '456', '1235', 'test')
);
DELETE FROM sys_product
WHERE product_name IN ('111111111', '123', '456', '1235', 'test');

-- 3. 补齐分类图标与排序
UPDATE sys_product_category SET icon = '💨', order_num = 1 WHERE category_id = 1;
UPDATE sys_product_category SET icon = '🍽️', order_num = 2 WHERE category_id = 2;
UPDATE sys_product_category SET icon = '🧼', order_num = 3 WHERE category_id = 3;
UPDATE sys_product_category SET icon = '🔥', order_num = 4 WHERE category_id = 4;
UPDATE sys_product_category SET icon = '🍞', order_num = 5 WHERE category_id = 5;
UPDATE sys_product_category SET icon = '💧', order_num = 6 WHERE category_id = 6;
UPDATE sys_product_category SET icon = '🍳', order_num = 7 WHERE category_id = 7;
UPDATE sys_product_category SET icon = '♨️', order_num = 8 WHERE category_id = 8;

-- 4. 演示轮播（补齐到 3 条）
INSERT INTO cms_banner (title, image_url, link_url, position, sort_no, status, create_by, create_time)
SELECT '智能厨房体验日', '/profile/upload/2026/11/30/1_20261130113236A001.jpg', '/news/4', 'home', 2, '2', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM cms_banner WHERE title = '智能厨房体验日');

INSERT INTO cms_banner (title, image_url, link_url, position, sort_no, status, create_by, create_time)
SELECT '全屋净水解决方案', '/profile/upload/2026/11/30/1_20261130113236A001.jpg', '/product?categoryId=6', 'home', 3, '2', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM cms_banner WHERE title = '全屋净水解决方案');

-- 5. 演示资讯（补齐到 2 篇）
INSERT INTO cms_article (category_id, title, summary, cover_image, content, author, source, status, sort_no, publish_time, view_count, create_by, create_time)
SELECT 3, '厨房焕新指南：如何挑选合适的洗碗机',
       '从容量、烘干方式到安装条件，一篇看懂洗碗机选购要点。',
       '/profile/upload/2026/11/30/1_20261130113236A001.jpg',
       '<p>挑选洗碗机时，建议重点关注容量、烘干方式与安装条件三个方面。</p><p>容量可按家庭人口选择，烘干方式优先考虑热风烘干，安装前需确认橱柜尺寸与水电位置。</p>',
       'admin', '华帝官网', '2', 2, NOW(), 0, 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM cms_article WHERE title = '厨房焕新指南：如何挑选合适的洗碗机');
