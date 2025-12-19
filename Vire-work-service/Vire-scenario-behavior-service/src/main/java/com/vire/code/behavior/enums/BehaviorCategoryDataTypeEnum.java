package com.vire.code.behavior.enums;

import com.vire.code.base.enums.BaseEnum;

/**
 * 行为的数据类型枚举
 * @author luohuanran@vire.cn
 * @date 2025/3/13 9:37
 */
public enum BehaviorCategoryDataTypeEnum implements BaseEnum<BehaviorCategoryDataTypeEnum> {

    /**
     * 行为
     */
    BEHAVIOR(0),

    /**
     * 逻辑节点
     */
    LOGICAL_NODE(1),

    /**
     * 原子行为节点
     */
    ATOMIC_BEHAVIOR_NODE(2),

    /**
     * 原子条件节点
     */
    ATOMIC_CONDITION(3),

    /**
     * 活动图
     */
    ACTIVITY_DIAGRAM(4),

    /**
     * 活动图动作节点
     */
    ACTIVITY_DIAGRAM_NODE(5),

    /**
     * 活动图条件节点
     */
    ACTIVITY_DIAGRAM_CONDITION(6),

    /**
     * 状态机
     */
    STATE_MACHINE(7),

    /**
     * 状态机节点
     */
    STATE_MACHINE_NODE(8),


    /**
     * 决策树
     */
    DECISION_TREE(9),

    /**
     * 状态机条件节点
     */
    STATE_MACHINE_CONDITION(10);

    private final int code;

    BehaviorCategoryDataTypeEnum(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
