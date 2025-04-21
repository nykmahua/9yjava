package com.vire.code.task.enums;

import com.vire.code.base.enums.BaseEnum;

import java.util.Arrays;
import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/12 9:33
 */
public enum NodeStatusEnum implements BaseEnum<NodeStatusEnum> {

    CLOSE(-1, "停止"),
    INIT(0, "空闲中"),
    RUNNING(1, "运行任务中"),
    REJECT(2, "任务饱和");

    private int code;
    private String desc;

    NodeStatusEnum(int code, String desc) {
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

    public static List<Integer> commonStatus() {
        return Arrays.asList(INIT.code, RUNNING.code, REJECT.code);
    }

    public static List<Integer> canExeStatus() {
        return Arrays.asList(INIT.code, RUNNING.code);
    }
}
