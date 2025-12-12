-- 用户表（核心表）
CREATE TABLE `t_user`(
                          `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
                          `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名（学号/工号）',
                          `password` VARCHAR(255) NOT NULL COMMENT '加密密码',
                          `email` VARCHAR(100) UNIQUE COMMENT '邮箱',
                          `phone` VARCHAR(20) COMMENT '手机号',
                          `real_name` VARCHAR(50) NOT NULL COMMENT '真实姓名',
                          `gender` TINYINT DEFAULT 0 COMMENT '性别（0:未知, 1:男, 2:女）',
                          `avatar` VARCHAR(255) COMMENT '头像URL',
                          `status` TINYINT DEFAULT 1 COMMENT '状态（0:禁用, 1:启用）',
                          `last_login_time` DATETIME COMMENT '最后登录时间',
                          `last_login_ip` VARCHAR(45) COMMENT '最后登录IP',
                          `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                          `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                          `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除（0:未删除, 1:已删除）',
                          INDEX `idx_username` (`username`),
                          INDEX `idx_email` (`email`),
                          INDEX `idx_phone` (`phone`)
) ENGINE=InnoDB COMMENT='用户表';

-- 用户角色表
CREATE TABLE `t_user_role` (
                               `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
                               `user_id` BIGINT NOT NULL COMMENT '用户ID',
                               `role_code` VARCHAR(20) NOT NULL COMMENT '角色代码',
                               `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
                               FOREIGN KEY (`user_id`) REFERENCES `t_user` (`id`) ON DELETE CASCADE,
                               UNIQUE KEY `uk_user_role` (`user_id`, `role_code`)
) ENGINE=InnoDB COMMENT='用户角色表';

-- 角色定义表
CREATE TABLE `t_role` (
                          `role_code` VARCHAR(30) PRIMARY KEY COMMENT '角色代码',
                          `role_number` INTEGER NOT NULL COMMENT '角色代码映射',
                          `role_name` VARCHAR(80) NOT NULL COMMENT '角色名称',
                          `description` VARCHAR(200) COMMENT '角色描述',
                          `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='角色定义表';

-- 初始化角色数据
INSERT INTO `t_role` (`role_code`, `role_number`,`role_name`, `description`) VALUES
                                                                   ('admin', 0,'administrator', 'own the system'),
                                                                   ('teacher',1, 'teacher', 'teacher'),
                                                                   ('student',2, 'student', 'student');
