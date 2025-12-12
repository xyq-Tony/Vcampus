package common.constant;

import lombok.Getter;

import java.sql.Time;
import java.util.Arrays;
import java.util.List;

@Getter
public enum SchedulePeriod {
    PERIOD_1("第1节", Time.valueOf("08:00:00"), Time.valueOf("08:45:00")),
    PERIOD_2("第2节", Time.valueOf("08:50:00"), Time.valueOf("09:35:00")),
    PERIOD_3("第3节", Time.valueOf("09:50:00"), Time.valueOf("10:35:00")),
    PERIOD_4("第4节", Time.valueOf("10:40:00"), Time.valueOf("11:25:00")),
    PERIOD_5("第5节", Time.valueOf("11:30:00"), Time.valueOf("12:15:00")),
    PERIOD_6("第6节", Time.valueOf("14:00:00"), Time.valueOf("14:45:00")),
    PERIOD_7("第7节", Time.valueOf("14:50:00"), Time.valueOf("15:35:00")),
    PERIOD_8("第8节", Time.valueOf("15:50:00"), Time.valueOf("16:35:00")),
    PERIOD_9("第9节", Time.valueOf("16:40:00"), Time.valueOf("17:25:00")),
    PERIOD_10("第10节", Time.valueOf("19:00:00"), Time.valueOf("19:45:00")),
    PERIOD_11("第11节", Time.valueOf("19:50:00"), Time.valueOf("20:35:00")),
    PERIOD_12("第12节", Time.valueOf("20:40:00"), Time.valueOf("21:25:00"));

    private final String name;
    private final Time startTime;
    private final Time endTime;

    SchedulePeriod(String name, Time startTime, Time endTime) {
        this.name = name;
        this.startTime = startTime;
        this.endTime = endTime;
    }
    // 根据节次获取时间信息 - 核心方法
    public static SchedulePeriod getByPeriod(int period) {
        if (period < 1 || period > values().length) {
            throw new IllegalArgumentException("无效的节次: " + period);
        }
        return values()[period - 1];
    }

    // 根据时间获取节次
    public static SchedulePeriod getByTime(Time time) {
        for (SchedulePeriod period : values()) {
            if (!time.before(period.startTime) && !time.after(period.endTime)) {
                return period;
            }
        }
        return null;
    }

    // 获取所有节次信息
    public static List<SchedulePeriod> getAllPeriods() {
        return Arrays.asList(values());
    }
}