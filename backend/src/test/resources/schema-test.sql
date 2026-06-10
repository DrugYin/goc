DROP TABLE IF EXISTS sys_role_route;
DROP TABLE IF EXISTS sys_route;
DROP TABLE IF EXISTS sys_audit_log;
DROP TABLE IF EXISTS sys_config;
DROP TABLE IF EXISTS sys_refresh_token;
DROP TABLE IF EXISTS sys_user_role;
DROP TABLE IF EXISTS sys_role;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS sys_contest_submission;
DROP TABLE IF EXISTS sys_contest_participant;
DROP TABLE IF EXISTS sys_contest_account;
DROP TABLE IF EXISTS sys_contest_problem;
DROP TABLE IF EXISTS sys_contest;
DROP TABLE IF EXISTS sys_daily_problem;
DROP TABLE IF EXISTS sys_problem_score;
DROP TABLE IF EXISTS sys_problem;

CREATE TABLE sys_problem (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    custom_id VARCHAR(50) NOT NULL UNIQUE,
    title VARCHAR(255) NOT NULL,
    status INT DEFAULT 1,
    url VARCHAR(500),
    difficulty INT DEFAULT 1,
    gmt_create DATETIME DEFAULT CURRENT_TIMESTAMP,
    gmt_modified DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE sys_problem_score (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    problem_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    score INT NOT NULL,
    detail VARCHAR(255) NOT NULL,
    raw_text VARCHAR(2000) NOT NULL,
    gmt_create DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_ranking (user_id, problem_id, score, gmt_create),
    INDEX idx_heatmap (user_id, gmt_create, score)
);

CREATE TABLE sys_daily_problem (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    daily_date DATE NOT NULL UNIQUE,
    problem_id BIGINT NOT NULL,
    gmt_create DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE sys_contest (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    description VARCHAR(1000),
    type VARCHAR(20) NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    status INT DEFAULT 1,
    gmt_create DATETIME DEFAULT CURRENT_TIMESTAMP,
    gmt_modified DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE sys_contest_problem (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    contest_id BIGINT NOT NULL,
    problem_id BIGINT NOT NULL,
    sort_order INT DEFAULT 0,
    UNIQUE (contest_id, problem_id)
);

CREATE TABLE sys_contest_account (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    contest_id BIGINT NOT NULL,
    real_name VARCHAR(50) NOT NULL,
    grade VARCHAR(50),
    class_name VARCHAR(50),
    username VARCHAR(50) NOT NULL,
    password VARCHAR(100) NOT NULL,
    status INT DEFAULT 1,
    gmt_create DATETIME DEFAULT CURRENT_TIMESTAMP,
    gmt_modified DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (contest_id, username)
);

CREATE TABLE sys_contest_participant (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    contest_id BIGINT NOT NULL,
    participant_type VARCHAR(20) NOT NULL,
    user_id BIGINT,
    account_id BIGINT,
    participant_name VARCHAR(50) NOT NULL,
    grade VARCHAR(50),
    class_name VARCHAR(50),
    gmt_create DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (contest_id, user_id),
    UNIQUE (contest_id, account_id)
);

CREATE TABLE sys_contest_submission (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    contest_id BIGINT NOT NULL,
    participant_id BIGINT NOT NULL,
    problem_id BIGINT NOT NULL,
    score INT NOT NULL,
    detail VARCHAR(255) NOT NULL,
    raw_text VARCHAR(2000) NOT NULL,
    submit_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO sys_problem (custom_id, title, status, url, difficulty)
VALUES ('001', '两数之和', 1, 'https://example.com/problems/001', 1);

CREATE TABLE sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(32) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    nickname VARCHAR(50),
    email VARCHAR(100),
    status INT DEFAULT 1,
    force_password_change BOOLEAN DEFAULT FALSE,
    gmt_create DATETIME DEFAULT CURRENT_TIMESTAMP,
    gmt_modified DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE sys_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(50) NOT NULL,
    description VARCHAR(255),
    admin_access BOOLEAN DEFAULT FALSE,
    system_role BOOLEAN DEFAULT FALSE,
    status INT DEFAULT 1,
    gmt_create DATETIME DEFAULT CURRENT_TIMESTAMP,
    gmt_modified DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE sys_user_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL
);

CREATE TABLE sys_refresh_token (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(128) NOT NULL UNIQUE,
    expires_at DATETIME NOT NULL,
    revoked BOOLEAN DEFAULT FALSE,
    gmt_create DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE sys_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    config_key VARCHAR(100) NOT NULL UNIQUE,
    config_value VARCHAR(500) NOT NULL,
    description VARCHAR(255),
    gmt_modified DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE sys_audit_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    actor_user_id BIGINT,
    action VARCHAR(50) NOT NULL,
    target_type VARCHAR(50),
    target_id VARCHAR(100),
    detail VARCHAR(1000),
    gmt_create DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE sys_route (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    path VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    title VARCHAR(100) NOT NULL,
    component VARCHAR(100) NOT NULL,
    icon VARCHAR(50),
    parent_id BIGINT DEFAULT 0,
    sort_order INT DEFAULT 0,
    visible BOOLEAN DEFAULT TRUE,
    status INT DEFAULT 1,
    gmt_create DATETIME DEFAULT CURRENT_TIMESTAMP,
    gmt_modified DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE sys_role_route (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_id BIGINT NOT NULL,
    route_id BIGINT NOT NULL
);

INSERT INTO sys_role (code, name, description, admin_access, system_role, status)
VALUES
('SUPER_ADMIN', '超级管理员', '拥有全部后台管理权限', TRUE, TRUE, 1),
('USER', '普通用户', '默认注册用户', FALSE, TRUE, 1);

INSERT INTO sys_config (config_key, config_value, description)
VALUES
('REGISTRATION_ENABLED', 'true', '是否开放公开注册'),
('DEFAULT_REGISTER_ROLE', 'USER', '公开注册默认角色');

INSERT INTO sys_user (username, password, nickname, status, force_password_change)
VALUES ('admin', '$2a$10$7ZdC/YR.Ryjr9ZADSOZYHe2H2foSS4cuqrM2BeBiJQz4L0LUw1DN2', '管理员', 1, TRUE);

INSERT INTO sys_user_role (user_id, role_id)
VALUES (1, 1);

INSERT INTO sys_route (path, name, title, component, icon, parent_id, sort_order, visible, status)
VALUES
('/admin/dashboard', 'AdminDashboard', '后台首页', 'AdminDashboard', 'DataBoard', 0, 10, TRUE, 1),
('/admin/users', 'AdminUsers', '用户管理', 'AdminUsers', 'User', 0, 20, TRUE, 1),
('/admin/roles', 'AdminRoles', '角色管理', 'AdminRoles', 'Lock', 0, 30, TRUE, 1),
('/admin/routes', 'AdminRoutes', '路由管理', 'AdminRoutes', 'Menu', 0, 40, TRUE, 1),
('/admin/config', 'AdminConfig', '项目配置', 'AdminConfig', 'Setting', 0, 50, TRUE, 1),
('/admin/audit-logs', 'AdminAuditLogs', '审计日志', 'AdminAuditLogs', 'Document', 0, 60, TRUE, 1),
('/admin/contests', 'AdminContests', '比赛管理', 'AdminContests', 'Trophy', 0, 70, TRUE, 1);

INSERT INTO sys_role_route (role_id, route_id)
SELECT 1, id FROM sys_route;
