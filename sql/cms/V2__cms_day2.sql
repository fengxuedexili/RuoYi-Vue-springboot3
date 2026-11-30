-- ============================================================
-- CMS V2（Day2）菜单与权限
-- 数据库：ry-vue
-- 说明：本脚本可重复执行（INSERT IGNORE / NOT EXISTS）
-- ============================================================

SET NAMES utf8mb4;

-- ---------- 1. 产品状态流转按钮 ----------
INSERT IGNORE INTO sys_menu
(menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES
(2032, '产品提交审核', 2015, 8, '', NULL, '', '', 1, 0, 'F', '0', '0', 'system:product:submit', '#', 'admin', NOW(), ''),
(2033, '产品审核',     2015, 9, '', NULL, '', '', 1, 0, 'F', '0', '0', 'system:product:audit',  '#', 'admin', NOW(), '');

-- ---------- 2. 内容管理目录与菜单 ----------
INSERT IGNORE INTO sys_menu
(menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES
(2100, '内容管理', 0, 5, 'cms', NULL, '', '', 1, 0, 'M', '0', '0', '', 'documentation', 'admin', NOW(), 'CMS内容管理目录'),
(2101, '轮播管理', 2100, 1, 'banner', 'cms/banner/index', '', '', 1, 0, 'C', '0', '0', 'cms:banner:list', 'picture', 'admin', NOW(), ''),
(2102, '资讯管理', 2100, 2, 'article', 'cms/article/index', '', '', 1, 0, 'C', '0', '0', 'cms:article:list', 'education', 'admin', NOW(), '');

-- ---------- 3. 轮播按钮权限 ----------
INSERT IGNORE INTO sys_menu
(menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES
(2103, '轮播查询', 2101, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'cms:banner:query',  '#', 'admin', NOW(), ''),
(2104, '轮播新增', 2101, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'cms:banner:add',    '#', 'admin', NOW(), ''),
(2105, '轮播修改', 2101, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'cms:banner:edit',   '#', 'admin', NOW(), ''),
(2106, '轮播删除', 2101, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'cms:banner:remove', '#', 'admin', NOW(), ''),
(2107, '轮播导出', 2101, 5, '', NULL, '', '', 1, 0, 'F', '0', '0', 'cms:banner:export', '#', 'admin', NOW(), '');

-- ---------- 4. 资讯按钮权限 ----------
INSERT IGNORE INTO sys_menu
(menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES
(2108, '资讯查询', 2102, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'cms:article:query',  '#', 'admin', NOW(), ''),
(2109, '资讯新增', 2102, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'cms:article:add',    '#', 'admin', NOW(), ''),
(2110, '资讯修改', 2102, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'cms:article:edit',   '#', 'admin', NOW(), ''),
(2111, '资讯删除', 2102, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'cms:article:remove', '#', 'admin', NOW(), ''),
(2112, '资讯导出', 2102, 5, '', NULL, '', '', 1, 0, 'F', '0', '0', 'cms:article:export', '#', 'admin', NOW(), '');

-- ---------- 5. 资讯分类种子数据 ----------
INSERT INTO cms_article_category (category_name, sort_no, status, create_by, create_time)
SELECT '公司新闻', 1, '0', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM cms_article_category WHERE category_name = '公司新闻');

INSERT INTO cms_article_category (category_name, sort_no, status, create_by, create_time)
SELECT '行业资讯', 2, '0', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM cms_article_category WHERE category_name = '行业资讯');

INSERT INTO cms_article_category (category_name, sort_no, status, create_by, create_time)
SELECT '产品动态', 3, '0', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM cms_article_category WHERE category_name = '产品动态');
