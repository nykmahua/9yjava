package com.vire.code.scenario.scenario.enums;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/23 15:24
 */
public enum ReplayRecordStateEnum {
    UPLOADING(0),
    UPLOADED(1),

    ;

    private int code;

    ReplayRecordStateEnum(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
