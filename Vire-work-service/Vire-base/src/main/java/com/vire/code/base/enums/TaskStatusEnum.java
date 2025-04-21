package com.vire.code.base.enums;

import java.util.Arrays;
import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/12 10:36
 */
public enum TaskStatusEnum implements BaseEnum<TaskStatusEnum> {

    WAITING(0, "等待中"),
    RUNNING(1, "执行中"),
    PAUSE(2, "暂停中"),
    SUCCESS(3, "成功"),
    FAILED(4, "失败"),
    ;

    private int code;
    private String desc;

    TaskStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    @Override
    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static List<Integer> availableStatus() {
        return Arrays.asList(RUNNING.code, PAUSE.code);
    }

    public static List<Integer> endStatus() {
        return Arrays.asList(SUCCESS.code, FAILED.code);
    }

    public static List<Integer> noEndStatus() {
        return Arrays.asList(WAITING.code, RUNNING.code, PAUSE.code);
    }
}
