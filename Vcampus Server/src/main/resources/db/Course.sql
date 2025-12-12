-- 课程表
CREATE TABLE `t_course` (
                            `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
                            `course_code` VARCHAR(20) NOT NULL COMMENT '课程代码',
                            `course_name` VARCHAR(100) NOT NULL COMMENT '课程名称',
                            `teacher_id` BIGINT NOT NULL COMMENT '教师ID',
                            `credit` TINYINT NOT NULL COMMENT '学分',
                            `max_capacity` INT NOT NULL COMMENT '最大容量',
                            `week_start` TINYINT NOT NULL COMMENT '起始周（1-20）',
                            `week_end` TINYINT NOT NULL COMMENT '结束周（1-20）',
                            `class_period` INT NOT NULL COMMENT '总课时数量',
                            `current_enrollment` INT DEFAULT 0 COMMENT '当前选课人数',
                            `semester` VARCHAR(20) NOT NULL COMMENT '学期（如:2023-FALL）',
                            `description` TEXT COMMENT '课程描述',
                            `status` TINYINT DEFAULT 1 COMMENT '状态（0:关闭, 1:开放选课）',
                            `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
                            `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                            `is_deleted` TINYINT DEFAULT 0,
                            FOREIGN KEY (`teacher_id`) REFERENCES `t_user` (`id`),
                            INDEX `idx_semester` (`semester`),
                            INDEX `idx_teacher` (`teacher_id`)
) ENGINE=InnoDB COMMENT='课程表';

-- 课程安排表（时间地点，含周次范围）
CREATE TABLE `t_course_schedule` (
                                     `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
                                     `course_id` BIGINT NOT NULL COMMENT '课程ID',
                                     `day_of_week` TINYINT NOT NULL COMMENT '星期几（1-7）',
                                     `start_time` TINYINT NOT NULL COMMENT '开始时间',
                                     `end_time` TINYINT NOT NULL COMMENT '结束时间',
                                     `location` VARCHAR(100) NOT NULL COMMENT '上课地点',
                                     `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
                                     `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                     `is_deleted` TINYINT DEFAULT 0,
                                     FOREIGN KEY (`course_id`) REFERENCES `t_course` (`id`) ON DELETE CASCADE,
                                     INDEX `idx_course_time` (`course_id`, `day_of_week`)
) ENGINE=InnoDB COMMENT='课程安排表（含周次范围）';


-- 学生选课表
CREATE TABLE `t_student_course` (
                                    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
                                    `student_id` BIGINT NOT NULL COMMENT '学生ID',
                                    `course_id` BIGINT NOT NULL COMMENT '课程ID',
                                    `selected_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '选课时间',
                                    `status` TINYINT DEFAULT 1 COMMENT '状态（0:已退课, 1:选课成功）',
                                    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
                                    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                    `is_deleted` TINYINT DEFAULT 0,
                                    FOREIGN KEY (`student_id`) REFERENCES `t_user` (`id`),
                                    FOREIGN KEY (`course_id`) REFERENCES `t_course` (`id`),
                                    UNIQUE KEY `uk_student_course` (`student_id`, `course_id`),
                                    INDEX `idx_student` (`student_id`),
                                    INDEX `idx_course` (`course_id`)
) ENGINE=InnoDB COMMENT='学生选课表';

CREATE TABLE t_course_location (
                             id BIGINT PRIMARY KEY AUTO_INCREMENT,
                             building VARCHAR(64) NOT NULL,
                             room_number VARCHAR(32) NOT NULL,
                             description VARCHAR(255),
                             `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
                             `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                             `is_deleted` TINYINT DEFAULT 0,
                             UNIQUE KEY uk_building_room (building, room_number)
);

