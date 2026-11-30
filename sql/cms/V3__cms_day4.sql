-- ============================================================
-- Day4：客户按钮权限 + CMS 三角色权限矩阵（可重复执行）
-- 说明：菜单编号 2130~2135 为客户模块按钮权限
-- ============================================================

-- 1. 客户模块按钮权限
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
SELECT 2130, '客户查询', 2018, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'system:customer:query', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2130);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
SELECT 2131, '客户新增', 2018, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'system:customer:add', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2131);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
SELECT 2132, '客户修改', 2018, 3, '', '', '', '', 1, 0, 'F', '0', '0', 'system:customer:edit', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2132);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
SELECT 2133, '客户删除', 2018, 4, '', '', '', '', 1, 0, 'F', '0', '0', 'system:customer:remove', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2133);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
SELECT 2134, '客户导出', 2018, 5, '', '', '', '', 1, 0, 'F', '0', '0', 'system:customer:export', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2134);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
SELECT 2135, '重置密码', 2018, 6, '', '', '', '', 1, 0, 'F', '0', '0', 'system:customer:resetPwd', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2135);

-- 2. CMS 三个角色
INSERT INTO sys_role (role_id, role_name, role_key, role_sort, data_scope, menu_check_strictly, dept_check_strictly, status, del_flag, create_by, create_time, remark)
SELECT 101, 'CMS编辑', 'cms_editor', 10, '1', 1, 1, '0', '0', 'admin', NOW(), '内容新增/编辑/提交审核，不可发布与删除'
WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE role_key = 'cms_editor');

INSERT INTO sys_role (role_id, role_name, role_key, role_sort, data_scope, menu_check_strictly, dept_check_strictly, status, del_flag, create_by, create_time, remark)
SELECT 102, 'CMS审核', 'cms_auditor', 11, '1', 1, 1, '0', '0', 'admin', NOW(), '审核通过/驳回，发布与下架'
WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE role_key = 'cms_auditor');

INSERT INTO sys_role (role_id, role_name, role_key, role_sort, data_scope, menu_check_strictly, dept_check_strictly, status, del_flag, create_by, create_time, remark)
SELECT 103, 'CMS管理员', 'cms_admin', 12, '1', 1, 1, '0', '0', 'admin', NOW(), '内容全部权限 + 分类/客户管理'
WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE role_key = 'cms_admin');

-- 3. 角色菜单分配
-- CMS编辑：产品查看/新增/修改/预览/提交审核 + 分类查看 + 轮播/资讯的查询/新增/修改
INSERT IGNORE INTO sys_role_menu (role_id, menu_id)
SELECT 101, menu_id FROM sys_menu
WHERE menu_id IN (2014, 2015, 2016, 2020, 2021, 2022, 2026, 2032,
                  2100, 2101, 2102, 2103, 2104, 2105, 2108, 2109, 2110);

-- CMS审核：产品查看/预览/审核/发布 + 轮播资讯查看
INSERT IGNORE INTO sys_role_menu (role_id, menu_id)
SELECT 102, menu_id FROM sys_menu
WHERE menu_id IN (2014, 2015, 2020, 2026, 2025, 2033,
                  2100, 2101, 2102, 2103, 2108);

-- CMS管理员：产品全部 + 内容管理全部 + 客户管理全部
INSERT IGNORE INTO sys_role_menu (role_id, menu_id)
SELECT 103, menu_id FROM sys_menu
WHERE menu_id IN (2014, 2015, 2016, 2020, 2021, 2022, 2023, 2024, 2025, 2026, 2032, 2033,
                  2100, 2101, 2102, 2103, 2104, 2105, 2106, 2107, 2108, 2109, 2110, 2111, 2112,
                  2017, 2018, 2130, 2131, 2132, 2133, 2134, 2135);

-- 4. 演示账号（密码同 admin/admin123，便于验收演示）
INSERT INTO sys_user (user_name, nick_name, password, status, del_flag, create_by, create_time)
SELECT 'cms_editor', '内容编辑', (SELECT password FROM sys_user WHERE user_name = 'admin'), '0', '0', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE user_name = 'cms_editor');

INSERT INTO sys_user (user_name, nick_name, password, status, del_flag, create_by, create_time)
SELECT 'cms_auditor', '内容审核', (SELECT password FROM sys_user WHERE user_name = 'admin'), '0', '0', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE user_name = 'cms_auditor');

INSERT INTO sys_user (user_name, nick_name, password, status, del_flag, create_by, create_time)
SELECT 'cms_admin', 'CMS管理员', (SELECT password FROM sys_user WHERE user_name = 'admin'), '0', '0', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE user_name = 'cms_admin');

INSERT IGNORE INTO sys_user_role (user_id, role_id)
SELECT user_id, 101 FROM sys_user WHERE user_name = 'cms_editor';

INSERT IGNORE INTO sys_user_role (user_id, role_id)
SELECT user_id, 102 FROM sys_user WHERE user_name = 'cms_auditor';

INSERT IGNORE INTO sys_user_role (user_id, role_id)
SELECT user_id, 103 FROM sys_user WHERE user_name = 'cms_admin';
