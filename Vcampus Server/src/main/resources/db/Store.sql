-- 商品分类表
CREATE TABLE `t_category` (
                                      `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
                                      `category_name` VARCHAR(50) NOT NULL COMMENT '分类名称',
                                      `parent_id` BIGINT DEFAULT NULL,
                                      `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
                                      `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                      `is_deleted` TINYINT DEFAULTVARCHAR(50) 0,
                                      FOREIGN KEY (`parent_id`) REFERENCES `t_category` (`id`)
) ENGINE=InnoDB COMMENT='商品分类表';

-- 商品表
CREATE TABLE `t_product` (
                             `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
                             `product_name` VARCHAR(100) NOT NULL COMMENT '商品名称',
                             `description` TEXT COMMENT '商品描述',
                             `category_id` BIGINT NOT NULL COMMENT '分类ID',
                             `price` DECIMAL(10,2) NOT NULL COMMENT '价格',
                             `stock` INT NOT NULL DEFAULT 0 COMMENT '库存',
                             `image_url` VARCHAR(255) COMMENT '商品图片',
                             `status` TINYINT DEFAULT 1 COMMENT '状态（0:下架, 1:上架）',
                             `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
                             `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                             `is_deleted` TINYINT DEFAULT 0,
                             FOREIGN KEY (`category_id`) REFERENCES `t_category` (`id`),
                             INDEX `idx_category` (`category_id`),
                             INDEX `idx_status` (`status`)
) ENGINE=InnoDB COMMENT='商品表';

-- 订单表
CREATE TABLE `t_order` (
                           `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
                           `order_number` VARCHAR(30) NOT NULL UNIQUE COMMENT '订单号',
                           `user_id` BIGINT NOT NULL COMMENT '用户ID',
                           `total_amount` DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
                           `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态（0:待支付, 1:已支付, 2:已取消）',
                           `is_deleted` TINYINT DEFAULT 0,
                           `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
                           `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                           FOREIGN KEY (`user_id`) REFERENCES `t_user` (`id`),
                           INDEX `idx_user` (`user_id`),
                           INDEX `idx_order_number` (`order_number`)
) ENGINE=InnoDB COMMENT='订单表';

-- 订单项表
CREATE TABLE `t_order_item` (
                                `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
                                `order_id` BIGINT NOT NULL COMMENT '订单ID',
                                `product_id` BIGINT NOT NULL COMMENT '商品ID',
                                `quantity` INT NOT NULL COMMENT '购买数量',
                                `unit_price` DECIMAL(10,2) NOT NULL COMMENT '单价',
                                `total_price` DECIMAL(10,2) NOT NULL COMMENT '总价',
                                `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
                                `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                `is_deleted` TINYINT DEFAULT 0,
                                FOREIGN KEY (`order_id`) REFERENCES `t_order` (`id`) ON DELETE CASCADE,
                                FOREIGN KEY (`product_id`) REFERENCES `t_product` (`id`),
                                INDEX `idx_order` (`order_id`)
) ENGINE=InnoDB COMMENT='订单项表';
-- 购物车表
CREATE TABLE t_cart (
                       id BIGINT PRIMARY KEY AUTO_INCREMENT,
                       user_id BIGINT UNIQUE NOT NULL,
                       update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                       FOREIGN KEY (`user_id`) REFERENCES `t_user` (`id`)
);
-- 购物车项表
CREATE TABLE t_cart_item (
                            id BIGINT PRIMARY KEY AUTO_INCREMENT,
                            cart_id BIGINT NOT NULL,
                            product_id BIGINT NOT NULL,
                            quantity INT NOT NULL,
                            price DECIMAL(10,2) NOT NULL,
                            `is_deleted` TINYINT DEFAULT 0,
                            `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
                            `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                            FOREIGN KEY (cart_id) REFERENCES t_cart(id),
                            FOREIGN KEY (product_id) REFERENCES t_product(id)
);
