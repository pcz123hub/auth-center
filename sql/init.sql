-- ==================================================
-- 统一认证与权限管理中心 - 数据库初始化脚本
-- ==================================================

CREATE DATABASE IF NOT EXISTS auth_center DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE auth_center;

-- ==================== 用户表 ====================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(64) NOT NULL COMMENT '用户名',
    password VARCHAR(256) NOT NULL COMMENT '密码（BCrypt加密）',
    real_name VARCHAR(64) DEFAULT NULL COMMENT '真实姓名',
    nickname VARCHAR(64) DEFAULT NULL COMMENT '昵称',
    email VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
    phone VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    avatar VARCHAR(512) DEFAULT NULL COMMENT '头像URL',
    user_type TINYINT DEFAULT 0 COMMENT '用户类型 0:系统用户 1:普通用户',
    status TINYINT DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
    expire_at DATETIME DEFAULT NULL COMMENT '账号过期时间',
    login_fail_count TINYINT DEFAULT 0 COMMENT '登录失败次数',
    lock_until DATETIME DEFAULT NULL COMMENT '锁定截止时间',
    last_login_ip VARCHAR(50) DEFAULT NULL COMMENT '最后登录IP',
    last_login_time DATETIME DEFAULT NULL COMMENT '最后登录时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除 0:未删 1:已删',
    create_by VARCHAR(64) DEFAULT NULL COMMENT '创建者',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by VARCHAR(64) DEFAULT NULL COMMENT '更新者',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_username (username),
    KEY idx_status (status),
    KEY idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- ==================== 角色表 ====================
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    role_code VARCHAR(64) NOT NULL COMMENT '角色编码',
    role_name VARCHAR(64) NOT NULL COMMENT '角色名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父角色ID（角色继承）',
    role_sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
    remark VARCHAR(256) DEFAULT NULL COMMENT '备注',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_by VARCHAR(64) DEFAULT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(64) DEFAULT NULL,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_role_code (role_code),
    KEY idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统角色表';

-- ==================== 权限（菜单）表 ====================
DROP TABLE IF EXISTS sys_permission;
CREATE TABLE sys_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '权限ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父权限ID',
    perm_name VARCHAR(64) NOT NULL COMMENT '权限名称',
    perm_code VARCHAR(128) DEFAULT NULL COMMENT '权限标识（如 sys:user:list）',
    perm_type TINYINT DEFAULT 1 COMMENT '类型 1:目录 2:菜单 3:按钮 4:接口',
    path VARCHAR(256) DEFAULT NULL COMMENT '路由路径',
    component VARCHAR(256) DEFAULT NULL COMMENT '组件路径',
    icon VARCHAR(64) DEFAULT NULL COMMENT '图标',
    perms VARCHAR(256) DEFAULT NULL COMMENT '权限标识集（逗号分隔）',
    sort INT DEFAULT 0 COMMENT '排序',
    visible TINYINT DEFAULT 1 COMMENT '是否可见 0:隐藏 1:显示',
    status TINYINT DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
    remark VARCHAR(256) DEFAULT NULL COMMENT '备注',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_by VARCHAR(64) DEFAULT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(64) DEFAULT NULL,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_parent_id (parent_id),
    KEY idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统权限/菜单表';

-- ==================== 用户-角色关联表 ====================
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_role (user_id, role_id),
    KEY idx_user_id (user_id),
    KEY idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户-角色关联表';

-- ==================== 角色-权限关联表 ====================
DROP TABLE IF EXISTS sys_role_permission;
CREATE TABLE sys_role_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    role_id BIGINT NOT NULL COMMENT '角色ID',
    permission_id BIGINT NOT NULL COMMENT '权限ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_role_perm (role_id, permission_id),
    KEY idx_role_id (role_id),
    KEY idx_perm_id (permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色-权限关联表';

-- ==================== 角色互斥表 ====================
DROP TABLE IF EXISTS sys_role_exclusion;
CREATE TABLE sys_role_exclusion (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    role_id_a BIGINT NOT NULL COMMENT '角色A',
    role_id_b BIGINT NOT NULL COMMENT '角色B（与A互斥，不能同时赋予同一用户）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_role_exclusion (role_id_a, role_id_b),
    KEY idx_role_a (role_id_a),
    KEY idx_role_b (role_id_b)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色互斥表';

-- ==================== OAuth2 客户端表 ====================
DROP TABLE IF EXISTS sys_oauth2_client;
CREATE TABLE sys_oauth2_client (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '客户端ID',
    client_id VARCHAR(64) NOT NULL COMMENT '客户端标识',
    client_secret VARCHAR(256) NOT NULL COMMENT '客户端密钥',
    client_name VARCHAR(128) NOT NULL COMMENT '客户端名称',
    grant_types VARCHAR(256) NOT NULL COMMENT '授权类型（逗号分隔）',
    redirect_uris VARCHAR(1024) DEFAULT NULL COMMENT '回调地址（逗号分隔）',
    scopes VARCHAR(256) DEFAULT NULL COMMENT '授权范围',
    auto_approve TINYINT DEFAULT 0 COMMENT '是否自动授权',
    access_token_validity INT DEFAULT 3600 COMMENT 'access_token有效期（秒）',
    refresh_token_validity INT DEFAULT 2592000 COMMENT 'refresh_token有效期（秒）',
    status TINYINT DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
    remark VARCHAR(256) DEFAULT NULL,
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_client_id (client_id),
    KEY idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='OAuth2客户端表';

-- ==================== 审计日志表 ====================
DROP TABLE IF EXISTS sys_audit_log;
CREATE TABLE sys_audit_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    log_type VARCHAR(32) NOT NULL COMMENT '日志类型 LOGIN|PERMISSION|OPERATION',
    user_id BIGINT DEFAULT NULL COMMENT '操作用户ID',
    username VARCHAR(64) DEFAULT NULL COMMENT '操作用户名',
    client_type VARCHAR(16) DEFAULT NULL COMMENT '客户端类型 WEB|MOBILE',
    ip_address VARCHAR(50) DEFAULT NULL COMMENT '操作IP',
    request_method VARCHAR(16) DEFAULT NULL COMMENT '请求方法',
    request_url VARCHAR(512) DEFAULT NULL COMMENT '请求URL',
    request_params TEXT DEFAULT NULL COMMENT '请求参数',
    action VARCHAR(128) NOT NULL COMMENT '操作描述',
    resource_type VARCHAR(64) DEFAULT NULL COMMENT '资源类型',
    resource_id VARCHAR(64) DEFAULT NULL COMMENT '资源ID',
    result_code INT DEFAULT NULL COMMENT '结果码',
    result_msg VARCHAR(256) DEFAULT NULL COMMENT '结果消息',
    duration BIGINT DEFAULT NULL COMMENT '耗时（毫秒）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    KEY idx_log_type (log_type),
    KEY idx_user_id (user_id),
    KEY idx_create_time (create_time),
    KEY idx_ip_address (ip_address)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审计日志表';

-- ==================== 登录记录表 ====================
DROP TABLE IF EXISTS sys_login_record;
CREATE TABLE sys_login_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    user_id BIGINT DEFAULT NULL COMMENT '用户ID',
    username VARCHAR(64) NOT NULL COMMENT '用户名',
    login_type VARCHAR(16) NOT NULL COMMENT '登录类型 LOGIN|LOGOUT',
    client_type VARCHAR(16) NOT NULL COMMENT '客户端类型 WEB|MOBILE',
    ip_address VARCHAR(50) DEFAULT NULL COMMENT '登录IP',
    user_agent VARCHAR(512) DEFAULT NULL COMMENT 'User-Agent',
    success TINYINT DEFAULT 1 COMMENT '是否成功 0:失败 1:成功',
    fail_reason VARCHAR(256) DEFAULT NULL COMMENT '失败原因',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
    KEY idx_user_id (user_id),
    KEY idx_username (username),
    KEY idx_create_time (create_time),
    KEY idx_success (success)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录记录表';

-- ==================== 初始数据 ====================

-- 初始超级管理员密码：admin123 (BCrypt)
INSERT INTO sys_user (id, username, password, real_name, nickname, user_type, status) VALUES
(1, 'admin', '$2a$10$hLDiew36eXwVtVR3zTG0BuO2qing81YRsmv0/nHRe0fRRJuwYh0O6', '系统管理员', '管理员', 0, 1);

INSERT INTO sys_role (id, role_code, role_name, role_sort, status, remark) VALUES
(1, 'ROLE_ADMIN', '超级管理员', 1, 1, '系统超级管理员，拥有所有权限'),
(2, 'ROLE_USER', '普通用户', 2, 1, '普通系统用户'),
(3, 'ROLE_DEVELOPER', '开发者', 3, 1, '开发者角色'),
(4, 'ROLE_AUDITOR', '审计员', 4, 1, '审计角色，仅查看权限');

INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1);

-- 系统管理目录
INSERT INTO sys_permission (id, parent_id, perm_name, perm_code, perm_type, path, icon, sort, remark) VALUES
(100, 0, '系统管理', NULL, 1, '/system', 'Setting', 1, '系统管理目录');

-- 用户管理菜单及按钮权限
INSERT INTO sys_permission (id, parent_id, perm_name, perm_code, perm_type, path, component, perms, sort, remark) VALUES
(101, 100, '用户管理', NULL, 2, '/system/user', '/system/user/index.vue', 'sys:user:list', 1, '用户管理菜单'),
(102, 101, '查询用户', 'sys:user:query', 3, NULL, NULL, NULL, 1, '查询用户'),
(103, 101, '新增用户', 'sys:user:add', 3, NULL, NULL, NULL, 2, '新增用户'),
(104, 101, '编辑用户', 'sys:user:edit', 3, NULL, NULL, NULL, 3, '编辑用户'),
(105, 101, '删除用户', 'sys:user:delete', 3, NULL, NULL, NULL, 4, '删除用户'),
(106, 101, '重置密码', 'sys:user:reset-pwd', 3, NULL, NULL, NULL, 5, '重置密码');

-- 角色管理菜单及按钮权限
INSERT INTO sys_permission (id, parent_id, perm_name, perm_code, perm_type, path, component, perms, sort, remark) VALUES
(201, 100, '角色管理', NULL, 2, '/system/role', '/system/role/index.vue', 'sys:role:list', 2, '角色管理菜单'),
(202, 201, '查询角色', 'sys:role:query', 3, NULL, NULL, NULL, 1, '查询角色'),
(203, 201, '新增角色', 'sys:role:add', 3, NULL, NULL, NULL, 2, '新增角色'),
(204, 201, '编辑角色', 'sys:role:edit', 3, NULL, NULL, NULL, 3, '编辑角色'),
(205, 201, '删除角色', 'sys:role:delete', 3, NULL, NULL, NULL, 4, '删除角色'),
(206, 201, '分配权限', 'sys:role:assign-perm', 3, NULL, NULL, NULL, 5, '分配权限');

-- 菜单管理菜单及按钮权限
INSERT INTO sys_permission (id, parent_id, perm_name, perm_code, perm_type, path, component, perms, sort, remark) VALUES
(301, 100, '菜单管理', NULL, 2, '/system/menu', '/system/menu/index.vue', 'sys:perm:list', 3, '菜单管理'),
(302, 301, '查询菜单', 'sys:perm:query', 3, NULL, NULL, NULL, 1, '查询菜单'),
(303, 301, '新增菜单', 'sys:perm:add', 3, NULL, NULL, NULL, 2, '新增菜单'),
(304, 301, '编辑菜单', 'sys:perm:edit', 3, NULL, NULL, NULL, 3, '编辑菜单'),
(305, 301, '删除菜单', 'sys:perm:delete', 3, NULL, NULL, NULL, 4, '删除菜单');

-- 授权管理 - OAuth2
INSERT INTO sys_permission (id, parent_id, perm_name, perm_code, perm_type, path, component, perms, sort, remark) VALUES
(401, 100, 'OAuth2管理', 'sys:oauth2:list', 2, '/system/oauth2', '/system/oauth2/index.vue', 'sys:oauth2:list', 5, 'OAuth2客户端管理'),
(402, 401, '新增客户端', 'sys:oauth2:add', 3, NULL, NULL, NULL, 1, '新增OAuth2客户端'),
(403, 401, '编辑客户端', 'sys:oauth2:edit', 3, NULL, NULL, NULL, 2, '编辑OAuth2客户端'),
(404, 401, '删除客户端', 'sys:oauth2:delete', 3, NULL, NULL, NULL, 3, '删除OAuth2客户端');

-- 审计日志
INSERT INTO sys_permission (id, parent_id, perm_name, perm_code, perm_type, path, icon, sort, remark) VALUES
(500, 0, '审计管理', NULL, 1, '/audit', 'Document', 6, '审计管理目录'),
(501, 500, '审计日志', 'sys:audit:list', 2, '/audit/log', '/audit/log/index.vue', 'sys:audit:list', 1, '审计日志查询'),
(502, 500, '登录记录', 'sys:audit:login-record', 2, '/audit/login', '/audit/login/index.vue', 'sys:audit:login-record', 2, '登录记录查询');

-- 给超级管理员分配所有权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, id FROM sys_permission
WHERE NOT EXISTS (SELECT 1 FROM sys_role_permission WHERE role_id = 1 AND permission_id = sys_permission.id);

-- OAuth2 初始客户端
INSERT INTO sys_oauth2_client (client_id, client_secret, client_name, grant_types, redirect_uris, scopes, auto_approve, access_token_validity, refresh_token_validity, status) VALUES
('auth-admin', '$2a$10$hLDiew36eXwVtVR3zTG0BuO2qing81YRsmv0/nHRe0fRRJuwYh0O6', '权限管理后台', 'authorization_code,password,refresh_token,client_credentials', 'http://localhost:8501/callback', 'read,write', 1, 3600, 2592000, 1),
('pms-system', '$2a$10$hLDiew36eXwVtVR3zTG0BuO2qing81YRsmv0/nHRe0fRRJuwYh0O6', 'PMS系统', 'authorization_code,refresh_token', 'http://localhost:8081/callback', 'read', 0, 3600, 2592000, 1),
('scm-system', '$2a$10$hLDiew36eXwVtVR3zTG0BuO2qing81YRsmv0/nHRe0fRRJuwYh0O6', 'SCM系统', 'authorization_code,refresh_token', 'http://localhost:8082/callback', 'read', 0, 3600, 2592000, 1);
