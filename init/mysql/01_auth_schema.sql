-- EnterpriseKB 认证授权库
CREATE DATABASE IF NOT EXISTS ekb_auth DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ekb_auth;

-- 部门表
DROP TABLE IF EXISTS sys_dept;
CREATE TABLE sys_dept (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '部门ID',
    parent_id   BIGINT       DEFAULT 0 COMMENT '父部门ID',
    ancestors   VARCHAR(255) DEFAULT '' COMMENT '祖级列表',
    name        VARCHAR(50)  NOT NULL COMMENT '部门名称',
    sort        INT          DEFAULT 0 COMMENT '显示顺序',
    leader      VARCHAR(20)  DEFAULT NULL COMMENT '负责人',
    status      TINYINT      DEFAULT 1 COMMENT '状态(1正常 0停用)',
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- 用户表
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    dept_id     BIGINT       DEFAULT NULL COMMENT '部门ID',
    username    VARCHAR(50)  NOT NULL COMMENT '登录账号',
    real_name   VARCHAR(50)  DEFAULT NULL COMMENT '真实姓名',
    password    VARCHAR(100) NOT NULL COMMENT '密码(BCrypt)',
    email       VARCHAR(50)  DEFAULT NULL COMMENT '邮箱',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    avatar      VARCHAR(255) DEFAULT NULL COMMENT '头像',
    status      TINYINT      DEFAULT 1 COMMENT '状态(1正常 0停用)',
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 角色表
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    name        VARCHAR(30)  NOT NULL COMMENT '角色名称',
    code        VARCHAR(30)  NOT NULL COMMENT '角色编码',
    data_scope  TINYINT      DEFAULT 1 COMMENT '数据范围(1全部 2本部门 3本部门及以下 4本人)',
    sort        INT          DEFAULT 0 COMMENT '显示顺序',
    status      TINYINT      DEFAULT 1 COMMENT '状态(1正常 0停用)',
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 菜单表
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
    parent_id   BIGINT       DEFAULT 0 COMMENT '父菜单ID',
    name        VARCHAR(50)  NOT NULL COMMENT '菜单名称',
    path        VARCHAR(200) DEFAULT '' COMMENT '路由地址',
    component   VARCHAR(255) DEFAULT NULL COMMENT '组件路径',
    perms       VARCHAR(100) DEFAULT NULL COMMENT '权限标识',
    type        TINYINT      DEFAULT 0 COMMENT '菜单类型(0目录 1菜单 2按钮)',
    icon        VARCHAR(100) DEFAULT '#' COMMENT '菜单图标',
    sort        INT          DEFAULT 0 COMMENT '显示顺序',
    visible     TINYINT      DEFAULT 1 COMMENT '是否可见(1是 0否)',
    status      TINYINT      DEFAULT 1 COMMENT '状态(1正常 0停用)',
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单权限表';

-- 用户-角色关联
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 角色-菜单关联
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    role_id BIGINT NOT NULL,
    menu_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- 登录日志
DROP TABLE IF EXISTS sys_login_log;
CREATE TABLE sys_login_log (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    user_id     BIGINT       DEFAULT NULL,
    username    VARCHAR(50)  DEFAULT '',
    ip          VARCHAR(50)  DEFAULT '',
    location    VARCHAR(255) DEFAULT '',
    browser     VARCHAR(50)  DEFAULT '',
    os          VARCHAR(50)  DEFAULT '',
    status      TINYINT      DEFAULT 1 COMMENT '1成功 0失败',
    msg         VARCHAR(255) DEFAULT '',
    login_time  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志';

-- 操作日志
DROP TABLE IF EXISTS sys_operation_log;
CREATE TABLE sys_operation_log (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    user_id       BIGINT       DEFAULT NULL,
    module        VARCHAR(50)  DEFAULT '',
    business_type VARCHAR(50)  DEFAULT '',
    method        VARCHAR(200) DEFAULT '',
    request_url   VARCHAR(255) DEFAULT '',
    request_param TEXT,
    response      TEXT,
    ip            VARCHAR(50)  DEFAULT '',
    cost_time     BIGINT        DEFAULT 0 COMMENT '耗时(毫秒)',
    create_time   DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志';

-- 初始化部门
INSERT INTO sys_dept (id, parent_id, ancestors, name, sort) VALUES
(1, 0, '0', '总公司', 0),
(2, 1, '0,1', '研发部', 0),
(3, 1, '0,1', '产品部', 1),
(4, 1, '0,1', '运营部', 2);

-- 初始化角色
INSERT INTO sys_role (id, name, code, data_scope, sort) VALUES
(1, '超级管理员', 'admin', 1, 0),
(2, '普通用户', 'user', 4, 1);

-- 初始化用户(密码: admin123 的 BCrypt)
INSERT INTO sys_user (id, dept_id, username, real_name, password, email, status) VALUES
(1, 2, 'admin', '超级管理员', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', 'admin@ekb.com', 1),
(2, 2, 'user', '普通用户', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', 'user@ekb.com', 1);

-- 用户角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1), (2, 2);

-- 初始化菜单
INSERT INTO sys_menu (id, parent_id, name, path, component, perms, type, icon, sort) VALUES
(1, 0, '工作台', '/dashboard', 'Dashboard', NULL, 1, 'DashboardOutlined', 0),
(2, 0, '知识库', '/knowledge', NULL, NULL, 0, 'BookOutlined', 1),
(3, 2, '知识空间', '/knowledge/workspace', 'knowledge/Workspace', 'kb:workspace:list', 1, 'AppstoreOutlined', 0),
(4, 2, '文档管理', '/knowledge/document', 'knowledge/Document', 'kb:document:list', 1, 'FileTextOutlined', 1),
(5, 2, '全文检索', '/knowledge/search', 'knowledge/Search', 'kb:search:list', 1, 'SearchOutlined', 2),
(6, 0, 'AI 助手', '/ai', NULL, NULL, 0, 'RobotOutlined', 2),
(7, 6, '智能问答', '/ai/chat', 'ai/Chat', 'ai:chat:list', 1, 'MessageOutlined', 0),
(8, 6, '文档摘要', '/ai/summary', 'ai/Summary', 'ai:summary:list', 1, 'FileSearchOutlined', 1),
(9, 0, '系统管理', '/system', NULL, NULL, 0, 'SettingOutlined', 3),
(10, 9, '用户管理', '/system/user', 'system/User', 'system:user:list', 1, 'UserOutlined', 0),
(11, 9, '角色管理', '/system/role', 'system/Role', 'system:role:list', 1, 'TeamOutlined', 1),
(12, 9, '部门管理', '/system/dept', '/system/Dept', 'system:dept:list', 1, 'ApartmentOutlined', 2),
(13, 9, '菜单管理', '/system/menu', 'system/Menu', 'system:menu:list', 1, 'MenuOutlined', 3),
(14, 9, '日志管理', '/system/log', 'system/Log', 'system:log:list', 1, 'LogsOutlined', 4);

-- 超级管理员拥有全部菜单
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, id FROM sys_menu;
