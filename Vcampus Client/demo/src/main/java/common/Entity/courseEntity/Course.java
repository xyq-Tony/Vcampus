package common.Entity.courseEntity;

import common.Entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Setter
@Getter
public class Course extends BaseEntity {
    private String courseCode;      // 课程代码
    private String courseName;      // 课程名称
    private Long teacherId;         // 任课教师ID
    private Integer credit;         // 学分
    private Integer maxCapacity;    // 最大容量
    private Integer weekStart;      // 起始周
    private Integer weekEnd;        // 结束周
    private Integer classPeriod;    // 总课时数
    private Integer currentEnrollment; // 当前已选人数（可选，避免和DB不一致）
    private String semester;        // 学期（如 2023-FALL）
    private String description;     // 课程描述
    private Integer status;         // 状态 (0:关闭, 1:开放)
    private Integer isDeleted;      // 逻辑删除标记

    private transient String teacherName;
    private transient String locationInfo;
    private transient String timeInfo;

    // 关键点：一门课程可能有多个上课安排
    private List<CourseSchedule> schedules;
}
