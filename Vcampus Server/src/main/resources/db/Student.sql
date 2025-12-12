CREATE TABLE `t_student` (
    `id` BIGINT NOT NULL COMMENT '学生信息ID',
    `stu_id` VARCHAR(20) NOT NULL UNIQUE COMMENT '学号',
    `age` SMALLINT COMMENT '年龄',
    `school_year` VARCHAR(20) COMMENT '学年',
    `semester` VARCHAR(20) COMMENT '学期',
    `class_id` VARCHAR(20) COMMENT '班级ID',
    `college` VARCHAR(100) COMMENT '学院名称',
    `emergency_number` VARCHAR(20) COMMENT '紧急联系电话',
    `family_number` SMALLINT COMMENT '家庭人数',

    FOREIGN KEY (`id`) REFERENCES `t_user` (`id`) ON DELETE CASCADE,
    -- 索引
    INDEX `idx_stu_id` (`stu_id`)
) ENGINE=InnoDB COMMENT='学生信息表';