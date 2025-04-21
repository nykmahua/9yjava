package com.vire.code.base.constants;

/**
 * @author luohuanran@vire.cn
 * @date 2024/10/10 10:57
 */
public enum RecycleEnum {
    SCENARIO(0, "想定"),
    MODEL(1, "仿真模型"),
    CASE(2, "案例"),
    REPLAY_FILE_LOG(3, "回放记录"),
    INDICATOR_SYSTEM(4, "指标体系"),
    THREE_DIMENSION_MODEL(5, "三维模型"),
    TWO_DIMENSION_PIC(6, "二维图片"),
    TASK(7, "任务"),
    LITERATURE(8, "文献")
    ;

    private int code;

    private String desc;

    RecycleEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
