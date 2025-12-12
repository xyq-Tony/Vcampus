

-- 账户表（调整后）
CREATE TABLE `t_bank_account` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `account_name` VARCHAR(25) NOT NULL COMMENT '账号名',
    `balance` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '余额',
    `max_deposit_limit` DECIMAL(12,2) NOT NULL DEFAULT 5000.00 COMMENT '最大存款限制',
    `status` TINYINT DEFAULT 1 COMMENT '状态（0:冻结, 1:正常）',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除 0:未删除 1:删除',
    FOREIGN KEY (`user_id`) REFERENCES `t_user` (`id`),
    -- INDEX `idx_account_no` (`account_no`),
    INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB COMMENT='账户表';

-- 交易记录表（调整后）
CREATE TABLE `t_transaction` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `account_id` BIGINT NOT NULL COMMENT '账户ID',
    `amount` DECIMAL(12,2) NOT NULL COMMENT '交易金额',
    `transaction_type` TINYINT NOT NULL COMMENT '交易类型（0:存款, 1:消费）',
    `description` VARCHAR(200) COMMENT '交易描述',
    `status` TINYINT DEFAULT 1 COMMENT '状态（0:失败, 1:成功）',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除 0:未删除 1:删除',
    FOREIGN KEY (`user_id`) REFERENCES `t_user` (`id`),
    FOREIGN KEY (`account_id`) REFERENCES `t_bank_account` (`id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB COMMENT='交易记录表';


---------------------------------------------------------------------------实例-----------------------

-- 1. 插入一个学生用户
INSERT INTO `t_user` (`username`, `password`, `email`, `phone`, `real_name`, `gender`)
VALUES ('xxx', '123456', '3350668339@qq.com', '13261056121', '春日野穹', 0);

-- 假设刚插入的用户 id = 1 （实际要看自增ID，可通过 LAST_INSERT_ID() 获取）
SET @userId = LAST_INSERT_ID();

-- 2. 给用户分配角色 student
INSERT INTO `t_user_role` (`user_id`, `role_code`)
VALUES (@userId, 'student');

-- 3. 创建两个银行账户
INSERT INTO `t_bank_account` (`user_id`, `account_name`, `balance`)
VALUES
(@userId, '穹妹的小钱包', 10000.00),
(@userId, '穹妹的饭卡', 5000.00);

INSERT INTO `t_bank_account` (`user_id`, `account_name`, `balance`, `max_deposit_limit`)
VALUES
(@userId, '穹妹的小钱包', 10000.00, 5000.00),
(@userId, '穹妹的饭卡', 5000.00, 5000.00);

-- 获取两个账户的ID
SET @account1 = LAST_INSERT_ID() - 1; -- 第一个账户ID
SET @account2 = LAST_INSERT_ID() - 2;     -- 第二个账户ID

-- 4. 往账户1插入交易记录：8条支出（transaction_type = 1），5条收入（transaction_type = 0）
INSERT INTO `t_transaction` (`user_id`, `account_id`, `amount`, `transaction_type`, `description`, `status`, `created_at`)
VALUES
-- 支出记录（8条）
(@userId, @account1, 2.50, 1, '商店购物-中性笔', 1,'2025-09-01 10:00:00'),
(@userId, @account1, 5999, 1, '商店购物-笔记本电脑', 1,'2025-09-01 15:30:09'),
(@userId, @account1, 5.00, 1, '商店购物-中性笔', 1,'2025-09-01 15:30:09'),
(@userId, @account1, 2.50, 1, '商店购物-中性笔', 1,'2025-09-10 18:42:38'),
(@userId, @account1, 89.00, 1, '消费-《Java编程思想》', 1,'2025-09-10 21:12:37'),
(@userId, @account1, 2.50, 1, '商店购物-中性笔', 1,'2025-09-10 10:00:08'),
(@userId, @account1, 59.00, 1, '消费-无线鼠标', 1,'2025-09-15 14:15:29'),
(@userId, @account1, 10.00, 1, '消费-笔记本', 1,'2025-09-15 18:20:59'),

-- 收入记录（5条）
(@userId, @account1, 500.00, 0,'充值', 1,'2025-09-01 13:28:39'),
(@userId, @account1, 800.00, 0, '充值', 1,'2025-09-01 18:20:12'),
(@userId, @account1, 200.00, 0, '充值', 1,'2025-09-10 20:10:52'),
(@userId, @account1, 150.00, 0, '充值', 1,'2025-09-15 11:23:45'),
(@userId, @account1, 300.00, 0, '充值', 1,'2025-09-15 16:23:14');

-- 5. 往账户2插入交易记录：3条支出，1条收入
INSERT INTO `t_transaction` (`user_id`, `account_id`, `amount`, `transaction_type`, `description`, `status`,`created_at`)
VALUES
-- 支出记录（3条）
(@userId, @account2, 5.00, 1, '商店购物-中性笔', 1,'2025-09-01 15:30:09'),
(@userId, @account2, 2.50, 1, '商店购物-中性笔', 1,'2025-09-10 18:42:38'),
(@userId, @account2, 89.00, 1, '消费-《Java编程思想》', 1,'2025-09-10 21:12:37'),
-- 收入记录（1条）
(@userId, @account2, 600.00, 0, '充值', 1,'2025-09-15 16:23:14');



