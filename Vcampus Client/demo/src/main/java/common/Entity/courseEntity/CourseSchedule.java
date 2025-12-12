package common.Entity.courseEntity;

import common.constant.SchedulePeriod;
import common.Entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CourseSchedule extends BaseEntity {
    private Long courseId;
    private Integer dayOfWeek;   // 1=周一, ..., 7=周日
    private Integer startTime;
    private Integer endTime;
    private String location;

    public CourseSchedule(){}

    public CourseSchedule(Long courseId, Integer dayOfWeek, Integer startTime, Integer endTime, String location) {
        this.courseId = courseId;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.location = location;
    }

    public CourseSchedule(Long id, Long courseId, Integer dayOfWeek, Integer startTime, Integer endTime, String location) {
        super(id);
        this.courseId = courseId;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.location = location;
    }

    public SchedulePeriod[] getPeriodTimeRange() {
        if (startTime == null || endTime == null) {
            return null;
        }
        SchedulePeriod startPeriod = SchedulePeriod.getByPeriod(startTime);
        SchedulePeriod endPeriod = SchedulePeriod.getByPeriod(endTime);
        if (startPeriod == null || endPeriod == null) {
            return null;
        }
        SchedulePeriod[] ret= new SchedulePeriod[2];
        ret[0]=startPeriod;
        ret[1]=endPeriod;
        return ret;
    }
}
