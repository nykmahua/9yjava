package com.vire.code.behavior.enums;

import com.vire.code.base.enums.BaseEnum;

/**
 * 行为树形结构节点类型枚举
 * @author luohuanran@vire.cn
 * @date 2025/3/13 9:38
 */
public enum BehaviorCategoryNodeTypeEnum implements BaseEnum<BehaviorCategoryNodeTypeEnum> {

    /**
     * 分类
     */
    CATEGORY(0),
    /**
     * 具体的数据节点
     */
    DATA(1),

    ;

    private final int code;

    BehaviorCategoryNodeTypeEnum(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
