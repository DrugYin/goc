-- 创建数据库表结构初始化脚本
-- 如果表已存在，则跳过创建

CREATE DATABASE IF NOT EXISTS goc_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE goc_db;

SET NAMES utf8mb4;

-- 创建题目表
CREATE TABLE IF NOT EXISTS sys_problem (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    custom_id VARCHAR(50) NOT NULL UNIQUE COMMENT '题目编号',
    title VARCHAR(255) NOT NULL COMMENT '题目名称',
    status INT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    url VARCHAR(500) COMMENT '题目链接',
    difficulty INT DEFAULT 1 COMMENT '难度等级：1-5',
    gmt_create DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    gmt_modified DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    INDEX idx_custom_id (custom_id),
    INDEX idx_difficulty (difficulty),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='题目表';

CREATE TABLE IF NOT EXISTS sys_problem_score (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    problem_id BIGINT NOT NULL COMMENT '题目ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    score INT NOT NULL COMMENT '得分',
    detail VARCHAR(255) NOT NULL COMMENT '测评详情',
    raw_text VARCHAR(2000) NOT NULL COMMENT '原始测评结果',
    gmt_create DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_problem_id (problem_id),
    INDEX idx_user_id (user_id),
    INDEX idx_gmt_create (gmt_create),
    INDEX idx_ranking (user_id, problem_id, score, gmt_create),
    INDEX idx_heatmap (user_id, gmt_create, score)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='题目测评成绩表';

CREATE TABLE IF NOT EXISTS sys_daily_problem (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    daily_date DATE NOT NULL COMMENT '每日题日期',
    problem_id BIGINT NOT NULL COMMENT '题目ID',
    gmt_create DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_daily_date (daily_date),
    INDEX idx_problem_id (problem_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='每日一题表';

CREATE TABLE IF NOT EXISTS sys_contest (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    title VARCHAR(100) NOT NULL COMMENT '比赛标题',
    description VARCHAR(1000) COMMENT '比赛说明',
    type VARCHAR(20) NOT NULL COMMENT '比赛类型：PUBLIC-公开赛，ACCOUNT-账号赛',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    status INT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    gmt_create DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    gmt_modified DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    INDEX idx_type (type),
    INDEX idx_time (start_time, end_time),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='比赛表';

CREATE TABLE IF NOT EXISTS sys_contest_problem (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    contest_id BIGINT NOT NULL COMMENT '比赛ID',
    problem_id BIGINT NOT NULL COMMENT '题目ID',
    sort_order INT DEFAULT 0 COMMENT '排序',
    UNIQUE KEY uk_contest_problem (contest_id, problem_id),
    INDEX idx_contest_id (contest_id),
    INDEX idx_problem_id (problem_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='比赛题目表';

CREATE TABLE IF NOT EXISTS sys_contest_account (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    contest_id BIGINT NOT NULL COMMENT '比赛ID',
    real_name VARCHAR(50) NOT NULL COMMENT '姓名',
    grade VARCHAR(50) COMMENT '年级',
    class_name VARCHAR(50) COMMENT '班级',
    username VARCHAR(50) NOT NULL COMMENT '比赛账号',
    password VARCHAR(100) NOT NULL COMMENT 'BCrypt密码哈希',
    status INT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    gmt_create DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    gmt_modified DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    UNIQUE KEY uk_contest_username (contest_id, username),
    INDEX idx_contest_id (contest_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='比赛账号表';

CREATE TABLE IF NOT EXISTS sys_contest_participant (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    contest_id BIGINT NOT NULL COMMENT '比赛ID',
    participant_type VARCHAR(20) NOT NULL COMMENT '参赛者类型：USER/ACCOUNT',
    user_id BIGINT COMMENT '普通用户ID',
    account_id BIGINT COMMENT '比赛账号ID',
    participant_name VARCHAR(50) NOT NULL COMMENT '参赛者显示名称',
    grade VARCHAR(50) COMMENT '年级',
    class_name VARCHAR(50) COMMENT '班级',
    gmt_create DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_contest_user (contest_id, user_id),
    UNIQUE KEY uk_contest_account (contest_id, account_id),
    INDEX idx_contest_id (contest_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='比赛参赛者表';

CREATE TABLE IF NOT EXISTS sys_contest_submission (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    contest_id BIGINT NOT NULL COMMENT '比赛ID',
    participant_id BIGINT NOT NULL COMMENT '参赛者ID',
    problem_id BIGINT NOT NULL COMMENT '题目ID',
    score INT NOT NULL COMMENT '得分',
    detail VARCHAR(255) NOT NULL COMMENT '测评详情',
    raw_text VARCHAR(2000) NOT NULL COMMENT '原始测评结果',
    submit_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    INDEX idx_contest_participant (contest_id, participant_id),
    INDEX idx_contest_problem (contest_id, problem_id),
    INDEX idx_submit_time (submit_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='比赛提交表';

-- 创建用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    username VARCHAR(32) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT 'BCrypt密码哈希',
    nickname VARCHAR(50) COMMENT '昵称',
    email VARCHAR(100) COMMENT '邮箱',
    status INT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    force_password_change TINYINT(1) DEFAULT 0 COMMENT '是否强制修改密码',
    gmt_create DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    gmt_modified DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    INDEX idx_username (username),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 创建角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    name VARCHAR(50) NOT NULL COMMENT '角色名称',
    description VARCHAR(255) COMMENT '角色描述',
    admin_access TINYINT(1) DEFAULT 0 COMMENT '是否可访问后台接口',
    system_role TINYINT(1) DEFAULT 0 COMMENT '是否系统内置角色',
    status INT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    gmt_create DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    gmt_modified DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    INDEX idx_code (code),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

CREATE TABLE IF NOT EXISTS sys_user_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    UNIQUE KEY uk_user_role (user_id, role_id),
    INDEX idx_user_id (user_id),
    INDEX idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关系表';

CREATE TABLE IF NOT EXISTS sys_route (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    path VARCHAR(100) NOT NULL UNIQUE COMMENT '前端路由路径',
    name VARCHAR(100) NOT NULL COMMENT '路由名称',
    title VARCHAR(100) NOT NULL COMMENT '菜单标题',
    component VARCHAR(100) NOT NULL COMMENT '前端组件白名单Key',
    icon VARCHAR(50) COMMENT '菜单图标',
    parent_id BIGINT DEFAULT 0 COMMENT '父级路由ID',
    sort_order INT DEFAULT 0 COMMENT '排序',
    visible TINYINT(1) DEFAULT 1 COMMENT '是否显示菜单',
    status INT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    gmt_create DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    gmt_modified DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    INDEX idx_parent_id (parent_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='后台路由表';

CREATE TABLE IF NOT EXISTS sys_role_route (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    route_id BIGINT NOT NULL COMMENT '路由ID',
    UNIQUE KEY uk_role_route (role_id, route_id),
    INDEX idx_role_id (role_id),
    INDEX idx_route_id (route_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色路由关系表';

CREATE TABLE IF NOT EXISTS sys_refresh_token (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    token_hash VARCHAR(128) NOT NULL UNIQUE COMMENT '刷新令牌SHA-256哈希',
    expires_at DATETIME NOT NULL COMMENT '过期时间',
    revoked TINYINT(1) DEFAULT 0 COMMENT '是否撤销',
    gmt_create DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_expires_at (expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='刷新令牌表';

CREATE TABLE IF NOT EXISTS sys_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    config_key VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
    config_value VARCHAR(500) NOT NULL COMMENT '配置值',
    description VARCHAR(255) COMMENT '配置描述',
    gmt_modified DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

CREATE TABLE IF NOT EXISTS sys_audit_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    actor_user_id BIGINT COMMENT '操作人用户ID',
    action VARCHAR(50) NOT NULL COMMENT '操作类型',
    target_type VARCHAR(50) COMMENT '目标类型',
    target_id VARCHAR(100) COMMENT '目标ID',
    detail VARCHAR(1000) COMMENT '详情',
    gmt_create DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_actor_user_id (actor_user_id),
    INDEX idx_action (action),
    INDEX idx_gmt_create (gmt_create)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='审计日志表';

-- 初始化角色、管理员、后台路由与配置
INSERT IGNORE INTO sys_role (id, code, name, description, admin_access, system_role, status) VALUES
(1, 'SUPER_ADMIN', '超级管理员', '拥有全部后台管理权限', 1, 1, 1),
(2, 'USER', '普通用户', '默认注册用户', 0, 1, 1);

INSERT IGNORE INTO sys_user (id, username, password, nickname, status, force_password_change) VALUES
(1, 'admin', '$2a$10$7ZdC/YR.Ryjr9ZADSOZYHe2H2foSS4cuqrM2BeBiJQz4L0LUw1DN2', '管理员', 1, 1);

INSERT IGNORE INTO sys_user_role (user_id, role_id) VALUES (1, 1);

INSERT IGNORE INTO sys_route (id, path, name, title, component, icon, parent_id, sort_order, visible, status) VALUES
(1, '/admin/dashboard', 'AdminDashboard', '后台首页', 'AdminDashboard', 'DataBoard', 0, 10, 1, 1),
(2, '/admin/users', 'AdminUsers', '用户管理', 'AdminUsers', 'User', 0, 20, 1, 1),
(3, '/admin/roles', 'AdminRoles', '角色管理', 'AdminRoles', 'Lock', 0, 30, 1, 1),
(4, '/admin/routes', 'AdminRoutes', '路由管理', 'AdminRoutes', 'Menu', 0, 40, 1, 1),
(5, '/admin/config', 'AdminConfig', '项目配置', 'AdminConfig', 'Setting', 0, 50, 1, 1),
(6, '/admin/audit-logs', 'AdminAuditLogs', '审计日志', 'AdminAuditLogs', 'Document', 0, 60, 1, 1),
(7, '/admin/contests', 'AdminContests', '比赛管理', 'AdminContests', 'Trophy', 0, 70, 1, 1);

INSERT IGNORE INTO sys_role_route (role_id, route_id)
SELECT 1, id FROM sys_route;

INSERT IGNORE INTO sys_config (config_key, config_value, description) VALUES
('REGISTRATION_ENABLED', 'true', '是否开放公开注册'),
('DEFAULT_REGISTER_ROLE', 'USER', '公开注册默认角色'),
('SITE_TITLE', 'GoC Problems', '站点标题'),
('SITE_ANNOUNCEMENT', '', '站点公告'),
('DEFAULT_PAGE_SIZE', '20', '默认分页大小'),
('CACHE_WARMUP_ENABLED', 'false', '是否启用缓存预热');

-- 插入示例数据（可选）
-- INSERT IGNORE INTO sys_problem (custom_id, title, url, difficulty) VALUES
-- ('001', '两数之和', 'https://leetcode.cn/problems/two-sum/', 1),
-- ('002', '反转链表', 'https://leetcode.cn/problems/reverse-linked-list/', 2),
-- ('003', '二叉树的中序遍历', 'https://leetcode.cn/problems/binary-tree-inorder-traversal/', 2),
-- ('004', '最长回文子串', 'https://leetcode.cn/problems/longest-palindromic-substring/', 3),
-- ('005', '合并K个升序链表', 'https://leetcode.cn/problems/merge-k-sorted-lists/', 4);
