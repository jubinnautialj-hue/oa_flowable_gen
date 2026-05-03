-- 使用数据库
USE oa_flowable;

-- 初始化角色数据
INSERT INTO sys_role (id, role_name, role_code, description, status, deleted) VALUES
(1, '超级管理员', 'SUPER_ADMIN', '拥有系统所有权限', 1, 0),
(2, '普通用户', 'USER', '普通用户角色', 1, 0),
(3, '经理', 'MANAGER', '部门经理角色', 1, 0);

-- 初始化菜单数据
-- 一级菜单
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, icon, sort, perms, status, visible, deleted) VALUES
(1, 0, '系统管理', 'catalog', '/system', null, 'Setting', 1, null, 1, 1, 0),
(2, 0, '流程管理', 'catalog', '/process', null, 'Document', 2, null, 1, 1, 0),
(3, 0, '工作台', 'catalog', '/workbench', null, 'HomeFilled', 3, null, 1, 1, 0);

-- 系统管理子菜单
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, icon, sort, perms, status, visible, deleted) VALUES
(101, 1, '用户管理', 'menu', '/system/user', 'system/user/index', 'User', 1, 'system:user:view', 1, 1, 0),
(102, 1, '角色管理', 'menu', '/system/role', 'system/role/index', 'Peoples', 2, 'system:role:view', 1, 1, 0),
(103, 1, '菜单管理', 'menu', '/system/menu', 'system/menu/index', 'Menu', 3, 'system:menu:view', 1, 1, 0);

-- 流程管理子菜单
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, icon, sort, perms, status, visible, deleted) VALUES
(201, 2, '流程定义', 'menu', '/process/definition', 'process/definition/index', 'Document', 1, 'process:definition:view', 1, 1, 0),
(202, 2, '流程实例', 'menu', '/process/instance', 'process/instance/index', 'List', 2, 'process:instance:view', 1, 1, 0),
(203, 2, '待办任务', 'menu', '/process/todo', 'process/todo/index', 'ChatDotRound', 3, 'process:task:view', 1, 1, 0);

-- 工作台子菜单
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, icon, sort, perms, status, visible, deleted) VALUES
(301, 3, '我的流程', 'menu', '/workbench/my-process', 'workbench/my-process/index', 'DocumentCopy', 1, 'workbench:my-process:view', 1, 1, 0),
(302, 3, '已办任务', 'menu', '/workbench/done', 'workbench/done/index', 'CircleCheck', 2, 'workbench:done:view', 1, 1, 0);

-- 菜单按钮权限
-- 用户管理按钮
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, icon, sort, perms, status, visible, deleted) VALUES
(10101, 101, '新增用户', 'button', null, null, null, 1, 'system:user:add', 1, 0, 0),
(10102, 101, '编辑用户', 'button', null, null, null, 2, 'system:user:edit', 1, 0, 0),
(10103, 101, '删除用户', 'button', null, null, null, 3, 'system:user:delete', 1, 0, 0);

-- 角色管理按钮
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, icon, sort, perms, status, visible, deleted) VALUES
(10201, 102, '新增角色', 'button', null, null, null, 1, 'system:role:add', 1, 0, 0),
(10202, 102, '编辑角色', 'button', null, null, null, 2, 'system:role:edit', 1, 0, 0),
(10203, 102, '删除角色', 'button', null, null, null, 3, 'system:role:delete', 1, 0, 0);

-- 菜单管理按钮
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, icon, sort, perms, status, visible, deleted) VALUES
(10301, 103, '新增菜单', 'button', null, null, null, 1, 'system:menu:add', 1, 0, 0),
(10302, 103, '编辑菜单', 'button', null, null, null, 2, 'system:menu:edit', 1, 0, 0),
(10303, 103, '删除菜单', 'button', null, null, null, 3, 'system:menu:delete', 1, 0, 0);

-- 初始化默认用户
-- 密码: 123456 (BCrypt加密，由 PasswordGenerator 生成，长度 60 字符)
INSERT INTO sys_user (id, username, password, nickname, email, phone, status, deleted) VALUES
(1, 'admin', '$2a$10$xoCZJjJCPDqk7v.Ge0tzw.aU8XszK5XvdbR2ORBqUI1RxPy.vp3Ey', '超级管理员', 'admin@oa.com', '13800138001', 1, 0),
(2, 'user', '$2a$10$xoCZJjJCPDqk7v.Ge0tzw.aU8XszK5XvdbR2ORBqUI1RxPy.vp3Ey', '普通用户', 'user@oa.com', '13800138002', 1, 0),
(3, 'manager', '$2a$10$xoCZJjJCPDqk7v.Ge0tzw.aU8XszK5XvdbR2ORBqUI1RxPy.vp3Ey', '部门经理', 'manager@oa.com', '13800138003', 1, 0);

-- 初始化用户角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1),  -- admin -> 超级管理员
(2, 2),  -- user -> 普通用户
(3, 3);  -- manager -> 经理

-- 初始化角色菜单关联
-- 超级管理员拥有所有菜单
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, id FROM sys_menu;

-- 普通用户菜单权限
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(2, 3),    -- 工作台
(2, 301),  -- 我的流程
(2, 302),  -- 已办任务
(2, 203);  -- 待办任务

-- 经理菜单权限
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(3, 2),    -- 流程管理
(3, 201),  -- 流程定义
(3, 202),  -- 流程实例
(3, 203),  -- 待办任务
(3, 3),    -- 工作台
(3, 301),  -- 我的流程
(3, 302);  -- 已办任务
