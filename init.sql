-- 创建数据库表结构初始化脚本
-- 如果表已存在，则跳过创建

CREATE DATABASE IF NOT EXISTS goc_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE goc_db;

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

-- 插入示例数据（可选）
-- INSERT IGNORE INTO sys_problem (custom_id, title, url, difficulty) VALUES
-- ('001', '两数之和', 'https://leetcode.cn/problems/two-sum/', 1),
-- ('002', '反转链表', 'https://leetcode.cn/problems/reverse-linked-list/', 2),
-- ('003', '二叉树的中序遍历', 'https://leetcode.cn/problems/binary-tree-inorder-traversal/', 2),
-- ('004', '最长回文子串', 'https://leetcode.cn/problems/longest-palindromic-substring/', 3),
-- ('005', '合并K个升序链表', 'https://leetcode.cn/problems/merge-k-sorted-lists/', 4);