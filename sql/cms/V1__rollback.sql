-- ============================================================
-- CMS V1 回滚脚本（Day1）
-- 警告：回滚会删除本期新增结构与数据，请在确认后执行
-- ============================================================

SET NAMES utf8mb4;

-- 1. 删除按钮权限
DELETE FROM sys_menu WHERE menu_id BETWEEN 2020 AND 2031;

-- 2. 删除字典
DELETE FROM sys_dict_data WHERE dict_type IN ('cms_content_status', 'cms_banner_position');
DELETE FROM sys_dict_type WHERE dict_type IN ('cms_content_status', 'cms_banner_position');

-- 3. 删除新增表
DROP TABLE IF EXISTS `cms_audit_log`;
DROP TABLE IF EXISTS `cms_article`;
DROP TABLE IF EXISTS `cms_article_category`;
DROP TABLE IF EXISTS `cms_banner`;

-- 4. 产品状态回滚：2已发布 -> 0正常，3已下架 -> 1下架
UPDATE sys_product
SET product_status = CASE product_status WHEN '2' THEN '0' WHEN '3' THEN '1' ELSE product_status END
WHERE product_status IN ('2', '3');

-- 5. 删除产品/分类新增字段
DROP PROCEDURE IF EXISTS drop_column_if_exists;
DELIMITER $$
CREATE PROCEDURE drop_column_if_exists(IN p_table VARCHAR(64), IN p_column VARCHAR(64))
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = p_table AND COLUMN_NAME = p_column
    ) THEN
        SET @ddl = CONCAT('ALTER TABLE `', p_table, '` DROP COLUMN `', p_column, '`');
        PREPARE stmt FROM @ddl;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$
DELIMITER ;

CALL drop_column_if_exists('sys_product', 'subtitle');
CALL drop_column_if_exists('sys_product', 'sort_no');
CALL drop_column_if_exists('sys_product', 'publish_time');
CALL drop_column_if_exists('sys_product', 'audit_by');
CALL drop_column_if_exists('sys_product', 'audit_time');
CALL drop_column_if_exists('sys_product', 'audit_remark');
CALL drop_column_if_exists('sys_product', 'seo_title');
CALL drop_column_if_exists('sys_product', 'seo_keywords');
CALL drop_column_if_exists('sys_product', 'seo_description');
CALL drop_column_if_exists('sys_product', 'version');
CALL drop_column_if_exists('sys_product_category', 'status');
CALL drop_column_if_exists('sys_product_category', 'icon');
CALL drop_column_if_exists('sys_product_category', 'image_url');

DROP PROCEDURE IF EXISTS drop_column_if_exists;
