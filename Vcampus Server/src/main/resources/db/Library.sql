-- 图书表
CREATE TABLE `t_book` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `isbn` varchar(20) NOT NULL,
  `title` varchar(200) NOT NULL,
  `author` varchar(100) DEFAULT NULL,
  `publisher` varchar(100) DEFAULT NULL,
  `category` varchar(50) DEFAULT NULL,
  `stock` int NOT NULL DEFAULT '0',
  `available` int NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_isbn` (`isbn`)
) ENGINE=InnoDB COMMENT='图书表';


-- 图书副本表
CREATE TABLE `t_book_item` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `isbn` varchar(20) NOT NULL,
      `status` varchar(10) NOT NULL,
      `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
      `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
      `location` varchar(255) DEFAULT NULL,
      `inLibrary` int DEFAULT NULL,
      `available` int DEFAULT NULL,
      `queue` int DEFAULT NULL,
      PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='图书副本表';

-- 借阅记录表
CREATE TABLE `t_borrow_record` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `item_id` BIGINT NOT NULL COMMENT '借阅的图书副本ID',
    `user_id` BIGINT NOT NULL COMMENT '借阅人ID',
    `borrow_date` DATE NOT NULL COMMENT '借阅日期',
    `due_date` DATE GENERATED ALWAYS AS (DATE_ADD(borrow_date, INTERVAL 1 MONTH)) STORED NOT NULL COMMENT '应还日期（自动设置为借阅日期后一个月）',
    `return_date` DATE DEFAULT NULL COMMENT '实际归还日期',
    `status` VARCHAR(10) COMMENT '状态',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='借阅记录表';

-- 预约记录表
CREATE TABLE `t_reserve_record` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `book_id` BIGINT NOT NULL COMMENT '预约的图书ID',
    `user_id` BIGINT NOT NULL COMMENT '预约人ID',
    `reserve_date` DATE NOT NULL COMMENT '预约日期',
    `notified_date` DATE COMMENT '到书日期',
    `due_date` DATE GENERATED ALWAYS AS (DATE_ADD(reserve_date, INTERVAL 1 MONTH)) STORED NOT NULL COMMENT '预约到期日期（自动设置为预约日期',
    `status` VARCHAR(10) COMMENT '状态',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='预约记录表';

-- 罚款记录表
CREATE TABLE `t_fine_record` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `book_id` BIGINT NOT NULL COMMENT '罚款的图书ID',
    `user_id` BIGINT NOT NULL COMMENT '罚款人ID',
    `fine_date` DATE NOT NULL COMMENT '罚款日期',
    `fine_amount` FLOAT COMMENT '罚款金额',
    `status` VARCHAR(10) COMMENT '状态',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='罚款记录表';


