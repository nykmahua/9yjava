package com.vire.code.scenario.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * 仿真配置-通用参数字段枚举
 */
@Getter
@AllArgsConstructor
public enum GeneralSettingFieldEnum {

    START_DATE("startDate","开始时间-日期",null),
    START_TIME("startTime","开始时间-时分秒",null),
    FRAME_TIME("frameTime","仿真步长",""),
    END_TIME("endTime","仿真时长","1 hours"),
    END_TIME_UNIT("endTimeUnit","仿真时长","minute"),
    MULTI_THREAD("multiThread","是否启用仿真线程",Boolean.FALSE),
    NUMBER_OF_THREADS("numberOfThreads","线程数量",4),
    MULTI_THREAD_UPDATE_INTERVAL("mutiThreadUpdateInterval","多线程更新时间","0 seconds"),
    PLATFORM_UPDATE_MULTIPLIER("platformUpdateMultiplier","平台更新间隔",1),
    SENSOR_UPDATE_MULTIPLIER("sensorUpdateMultiplier","传感器更新间隔",1),
    SENSOR_UPDATE_BREAK_TIME("sensorUpdateBreakTime","传感器更新超时时间","0.5 seconds"),
    PROCESS_PRIORITY("processPriority","进程优先级","normal"),

    ;

    private final String fieldName;

    private final String description;

    private final Object defaultValue;

    private static final DateTimeFormatter START_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final DateTimeFormatter START_TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    public Object getDefaultValue() {
        return getDefaultValue(LocalDateTime.now());
    }

    public Object getDefaultValue(LocalDateTime currentDateTime) {
        if (START_DATE == this) {
            return currentDateTime.format(START_DATE_FORMATTER);
        }
        if (START_TIME == this) {
            return currentDateTime.format(START_TIME_FORMATTER);
        }
        return defaultValue;
    }

    public Object getValueOrDefault(Map<String, Object> generalSetting, LocalDateTime currentDateTime) {
        Object value = generalSetting.get(fieldName);
        return value == null ? getDefaultValue(currentDateTime) : value;
    }
}
