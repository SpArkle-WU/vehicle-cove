-- =====================================================
-- 菜单路径修复迁移脚本
-- 修复 sys_menu 表中组件路径与实际 Vue 文件名不一致的问题
-- 执行前请先备份 sys_menu 表
-- =====================================================

-- 1. 修复试驾预约信息: test/driverInfo/index → business/driveInfo/index
UPDATE sys_menu SET component = 'business/driveInfo/index', update_by = 'admin', update_time = sysdate()
WHERE menu_id = 2032 AND component = 'test/driverInfo/index';

-- 2. 修复 病假单管理 > 我的病假单: business/leaveAudit/index → business/sickLeaveAudit/index
UPDATE sys_menu SET component = 'business/sickLeaveAudit/index', update_by = 'admin', update_time = sysdate()
WHERE menu_id = 2034 AND component = 'business/leaveAudit/index';

-- 3. 修复 病假单管理 > 待我审批: business/leaveAudit/todo → business/sickLeaveAudit/sickLeaveTodo
UPDATE sys_menu SET component = 'business/sickLeaveAudit/sickLeaveTodo', update_by = 'admin', update_time = sysdate()
WHERE menu_id = 2035 AND component = 'business/leaveAudit/todo';

-- 4. 修复 病假单管理 > 我已审批: business/sickLeave/doneList → business/sickLeaveAudit/sickLeaveDone
UPDATE sys_menu SET component = 'business/sickLeaveAudit/sickLeaveDone', update_by = 'admin', update_time = sysdate()
WHERE menu_id = 2036 AND component = 'business/sickLeave/doneList';

-- 5. 修复 病假单 > 病假单申请: business/leave/index → business/sickLeaveAudit/index
UPDATE sys_menu SET component = 'business/sickLeaveAudit/index', update_by = 'admin', update_time = sysdate()
WHERE menu_id = 2042 AND component = 'business/leave/index';

-- 6. 修复 病假单 > 病假单审核: business/leaveAudit/index → business/sickLeaveAudit/index
UPDATE sys_menu SET component = 'business/sickLeaveAudit/index', update_by = 'admin', update_time = sysdate()
WHERE menu_id = 2048 AND component = 'business/leaveAudit/index';

-- 7. 修复 病假单 > 病假单待办: business/leaveAudit/todo → business/sickLeaveAudit/sickLeaveTodo
UPDATE sys_menu SET component = 'business/sickLeaveAudit/sickLeaveTodo', update_by = 'admin', update_time = sysdate()
WHERE menu_id = 2051 AND component = 'business/leaveAudit/todo';

-- 8. 修复 病假单 > 病假单已办: business/leaveAudit/done → business/sickLeaveAudit/sickLeaveDone
UPDATE sys_menu SET component = 'business/sickLeaveAudit/sickLeaveDone', update_by = 'admin', update_time = sysdate()
WHERE menu_id = 2053 AND component = 'business/leaveAudit/done';

-- =====================================================
-- 2. 新增缺失的业务菜单
-- =====================================================

-- 智慧停车目录
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES (2060, '智慧停车', 0, 6, 'parking', NULL, '', '', 1, 0, 'M', '0', '0', '', 'dashboard', 'admin', sysdate(), '智慧停车目录');

-- 车位实时监控
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES (2061, '车位监控', 2060, 1, 'parkingSpot', 'business/parkingSpot/index', '', '', 1, 0, 'C', '0', '0', 'business:parkingSpot:list', 'location', 'admin', sysdate(), '车位实时监控菜单');

-- 车位监控按钮权限
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES (2065, '车位查询', 2061, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'business:parkingSpot:query', '#', 'admin', sysdate(), '');
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES (2066, '车位导出', 2061, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'business:parkingSpot:export', '#', 'admin', sysdate(), '');

-- 客户管理 (放在养修预约目录下)
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES (2062, '客户管理', 2000, 5, 'customerManager', 'business/customerManager/index', '', '', 1, 0, 'C', '0', '0', 'business:customerManager:list', 'peoples', 'admin', sysdate(), '客户管理菜单');

-- 客户管理按钮权限
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES (2067, '客户查询', 2062, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'business:customerManager:query', '#', 'admin', sysdate(), '');
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES (2068, '客户新增', 2062, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'business:customerManager:add', '#', 'admin', sysdate(), '');
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES (2069, '客户修改', 2062, 3, '', '', '', '', 1, 0, 'F', '0', '0', 'business:customerManager:edit', '#', 'admin', sysdate(), '');
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES (2070, '客户删除', 2062, 4, '', '', '', '', 1, 0, 'F', '0', '0', 'business:customerManager:remove', '#', 'admin', sysdate(), '');

-- 结算单明细 (放在结算单目录下)
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES (2063, '结算单明细', 2008, 2, 'statementItem', 'business/statementItem/index', '', '', 1, 0, 'C', '0', '0', 'business:statementItem:list', 'list', 'admin', sysdate(), '结算单明细菜单');

-- 结算单明细按钮权限
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES (2071, '明细查询', 2063, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'business:statementItem:query', '#', 'admin', sysdate(), '');
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES (2072, '明细新增', 2063, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'business:statementItem:add', '#', 'admin', sysdate(), '');
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES (2073, '明细修改', 2063, 3, '', '', '', '', 1, 0, 'F', '0', '0', 'business:statementItem:edit', '#', 'admin', sysdate(), '');
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES (2074, '明细删除', 2063, 4, '', '', '', '', 1, 0, 'F', '0', '0', 'business:statementItem:remove', '#', 'admin', sysdate(), '');

-- =====================================================
-- 3. 为业务角色(3,4)分配新增菜单的权限
-- =====================================================
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (3, 2060);
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (3, 2061);
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (3, 2062);
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (3, 2063);
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (3, 2065);
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (3, 2066);
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (3, 2067);
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (3, 2068);
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (3, 2069);
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (3, 2070);
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (3, 2071);
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (3, 2072);
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (3, 2073);
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (3, 2074);
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (4, 2060);
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (4, 2061);
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (4, 2062);
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (4, 2063);
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (4, 2065);
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (4, 2066);
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (4, 2067);
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (4, 2068);
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (4, 2069);
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (4, 2070);
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (4, 2071);
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (4, 2072);
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (4, 2073);
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (4, 2074);
