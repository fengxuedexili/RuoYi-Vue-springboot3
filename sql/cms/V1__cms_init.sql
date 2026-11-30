-- ============================================================
-- CMS V1 初始化脚本（Day1）
-- 数据库：ry-vue
-- 说明：
--   1. 本脚本可重复执行，表结构与字段均做了存在性判断；
--   2. product_status 语义迁移为：0草稿 1待审核 2已发布 3已下架；
--   3. 执行前请先备份：mysqldump --databases ry-vue > backup.sql
-- ============================================================

SET NAMES utf8mb4;

-- ---------- 0. 通用字段新增过程 ----------
DROP PROCEDURE IF EXISTS add_column_if_not_exists;
DELIMITER $$
CREATE PROCEDURE add_column_if_not_exists(IN p_table VARCHAR(64), IN p_column VARCHAR(64), IN p_definition TEXT)
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = p_table AND COLUMN_NAME = p_column
    ) THEN
        SET @ddl = CONCAT('ALTER TABLE `', p_table, '` ADD COLUMN ', p_definition);
        PREPARE stmt FROM @ddl;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$
DELIMITER ;

-- ---------- 1. 产品表扩展 ----------
CALL add_column_if_not_exists('sys_product', 'subtitle', '`subtitle` varchar(200) NULL COMMENT ''副标题'' AFTER `product_name`');
CALL add_column_if_not_exists('sys_product', 'sort_no', '`sort_no` int NOT NULL DEFAULT 0 COMMENT ''排序号'' AFTER `product_status`');
CALL add_column_if_not_exists('sys_product', 'publish_time', '`publish_time` datetime NULL COMMENT ''发布时间''');
CALL add_column_if_not_exists('sys_product', 'audit_by', '`audit_by` varchar(64) NULL COMMENT ''审核人''');
CALL add_column_if_not_exists('sys_product', 'audit_time', '`audit_time` datetime NULL COMMENT ''审核时间''');
CALL add_column_if_not_exists('sys_product', 'audit_remark', '`audit_remark` varchar(500) NULL COMMENT ''审核意见''');
CALL add_column_if_not_exists('sys_product', 'seo_title', '`seo_title` varchar(200) NULL COMMENT ''SEO标题''');
CALL add_column_if_not_exists('sys_product', 'seo_keywords', '`seo_keywords` varchar(255) NULL COMMENT ''SEO关键词''');
CALL add_column_if_not_exists('sys_product', 'seo_description', '`seo_description` varchar(500) NULL COMMENT ''SEO描述''');
CALL add_column_if_not_exists('sys_product', 'version', '`version` int NOT NULL DEFAULT 0 COMMENT ''乐观锁版本''');

-- 状态语义迁移（仅处理旧值，重复执行安全）
UPDATE sys_product
SET product_status = CASE product_status WHEN '0' THEN '2' WHEN '1' THEN '3' ELSE product_status END
WHERE product_status IN ('0', '1');

UPDATE sys_product
SET publish_time = COALESCE(update_time, create_time)
WHERE product_status = '2' AND publish_time IS NULL;

-- ---------- 2. 产品分类扩展 ----------
CALL add_column_if_not_exists('sys_product_category', 'status', '`status` char(1) NOT NULL DEFAULT ''0'' COMMENT ''状态（0正常 1停用）''');
CALL add_column_if_not_exists('sys_product_category', 'icon', '`icon` varchar(100) NULL COMMENT ''分类图标''');
CALL add_column_if_not_exists('sys_product_category', 'image_url', '`image_url` varchar(255) NULL COMMENT ''分类图片''');

DROP PROCEDURE IF EXISTS add_column_if_not_exists;

-- ---------- 3. 首页轮播 ----------
CREATE TABLE IF NOT EXISTS `cms_banner` (
    `banner_id` bigint NOT NULL AUTO_INCREMENT COMMENT '轮播ID',
    `title` varchar(100) NOT NULL COMMENT '标题',
    `image_url` varchar(255) NOT NULL COMMENT '图片地址',
    `link_url` varchar(255) DEFAULT NULL COMMENT '跳转链接',
    `position` varchar(30) NOT NULL DEFAULT 'home' COMMENT '展示位置',
    `sort_no` int NOT NULL DEFAULT 0 COMMENT '排序号',
    `status` char(1) NOT NULL DEFAULT '0' COMMENT '0草稿 1待审核 2已发布 3已下架',
    `start_time` datetime DEFAULT NULL COMMENT '生效开始时间',
    `end_time` datetime DEFAULT NULL COMMENT '生效结束时间',
    `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`banner_id`),
    KEY `idx_position_status` (`position`, `status`, `sort_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='首页轮播';

-- ---------- 4. 资讯分类与资讯 ----------
CREATE TABLE IF NOT EXISTS `cms_article_category` (
    `category_id` bigint NOT NULL AUTO_INCREMENT COMMENT '资讯分类ID',
    `category_name` varchar(50) NOT NULL COMMENT '分类名称',
    `sort_no` int NOT NULL DEFAULT 0 COMMENT '排序号',
    `status` char(1) NOT NULL DEFAULT '0' COMMENT '状态（0正常 1停用）',
    `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资讯分类';

CREATE TABLE IF NOT EXISTS `cms_article` (
    `article_id` bigint NOT NULL AUTO_INCREMENT COMMENT '资讯ID',
    `category_id` bigint DEFAULT NULL COMMENT '资讯分类ID',
    `title` varchar(200) NOT NULL COMMENT '标题',
    `summary` varchar(500) DEFAULT NULL COMMENT '摘要',
    `cover_image` varchar(255) DEFAULT NULL COMMENT '封面图',
    `content` longtext COMMENT '正文',
    `author` varchar(50) DEFAULT NULL COMMENT '作者',
    `source` varchar(100) DEFAULT NULL COMMENT '来源',
    `status` char(1) NOT NULL DEFAULT '0' COMMENT '0草稿 1待审核 2已发布 3已下架',
    `sort_no` int NOT NULL DEFAULT 0 COMMENT '排序号',
    `publish_time` datetime DEFAULT NULL COMMENT '发布时间',
    `view_count` int NOT NULL DEFAULT 0 COMMENT '浏览量',
    `seo_title` varchar(200) DEFAULT NULL COMMENT 'SEO标题',
    `seo_keywords` varchar(255) DEFAULT NULL COMMENT 'SEO关键词',
    `seo_description` varchar(500) DEFAULT NULL COMMENT 'SEO描述',
    `audit_by` varchar(64) DEFAULT NULL COMMENT '审核人',
    `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
    `audit_remark` varchar(500) DEFAULT NULL COMMENT '审核意见',
    `version` int NOT NULL DEFAULT 0 COMMENT '乐观锁版本',
    `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`article_id`),
    KEY `idx_category_status` (`category_id`, `status`, `publish_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资讯文章';

-- ---------- 5. 审核日志 ----------
CREATE TABLE IF NOT EXISTS `cms_audit_log` (
    `log_id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `content_type` varchar(30) NOT NULL COMMENT '内容类型 product/banner/article',
    `content_id` bigint NOT NULL COMMENT '内容ID',
    `action` varchar(30) NOT NULL COMMENT 'submit/approve/reject/publish/offline',
    `remark` varchar(500) DEFAULT NULL COMMENT '审核意见',
    `operator` varchar(64) NOT NULL COMMENT '操作人',
    `operate_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (`log_id`),
    KEY `idx_content` (`content_type`, `content_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='内容审核日志';

-- ---------- 6. 按钮权限（产品 / 产品分类） ----------
INSERT IGNORE INTO sys_menu
(menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES
(2020, '产品查询', 2015, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'system:product:query',   '#', 'admin', NOW(), ''),
(2021, '产品新增', 2015, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'system:product:add',     '#', 'admin', NOW(), ''),
(2022, '产品修改', 2015, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'system:product:edit',    '#', 'admin', NOW(), ''),
(2023, '产品删除', 2015, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'system:product:remove',  '#', 'admin', NOW(), ''),
(2024, '产品导出', 2015, 5, '', NULL, '', '', 1, 0, 'F', '0', '0', 'system:product:export',  '#', 'admin', NOW(), ''),
(2025, '产品发布', 2015, 6, '', NULL, '', '', 1, 0, 'F', '0', '0', 'system:product:publish', '#', 'admin', NOW(), ''),
(2026, '产品预览', 2015, 7, '', NULL, '', '', 1, 0, 'F', '0', '0', 'system:product:preview', '#', 'admin', NOW(), ''),
(2027, '分类查询', 2016, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'system:productCategory:query',  '#', 'admin', NOW(), ''),
(2028, '分类新增', 2016, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'system:productCategory:add',    '#', 'admin', NOW(), ''),
(2029, '分类修改', 2016, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'system:productCategory:edit',   '#', 'admin', NOW(), ''),
(2030, '分类删除', 2016, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'system:productCategory:remove', '#', 'admin', NOW(), ''),
(2031, '分类导出', 2016, 5, '', NULL, '', '', 1, 0, 'F', '0', '0', 'system:productCategory:export', '#', 'admin', NOW(), '');

-- ---------- 7. 字典 ----------
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, remark)
SELECT 11, 'CMS内容状态', 'cms_content_status', '0', 'admin', NOW(), 'CMS内容状态'
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE dict_type = 'cms_content_status');

INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, remark)
SELECT 12, '轮播位置', 'cms_banner_position', '0', 'admin', NOW(), '轮播展示位置'
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE dict_type = 'cms_banner_position');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
SELECT 1, '草稿', '0', 'cms_content_status', '', 'info', 'N', '0', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'cms_content_status' AND dict_value = '0');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
SELECT 2, '待审核', '1', 'cms_content_status', '', 'warning', 'N', '0', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'cms_content_status' AND dict_value = '1');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
SELECT 3, '已发布', '2', 'cms_content_status', '', 'success', 'N', '0', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'cms_content_status' AND dict_value = '2');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
SELECT 4, '已下架', '3', 'cms_content_status', '', 'danger', 'N', '0', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'cms_content_status' AND dict_value = '3');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
SELECT 1, '首页轮播', 'home', 'cms_banner_position', '', 'primary', 'Y', '0', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'cms_banner_position' AND dict_value = 'home');
