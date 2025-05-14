package com.vire.code.behavior.enums;

import com.vire.code.base.enums.BaseEnum;

/**
 * 行为的建模方式枚举
 * @author luohuanran@vire.cn
 * @date 2025/3/13 9:37
 */
public enum BehaviorTypeEnum implements BaseEnum<BehaviorTypeEnum> {

    /**
     * 状态机
     */
    STATE(0),

    /**
     * TREE
     */
    TREE(1),

    ;
    private final int code;

    BehaviorTypeEnum(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
