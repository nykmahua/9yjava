package com.vire.code.behavior.constant;

import com.google.common.collect.Lists;
import com.vire.code.behavior.enums.BehaviorCategoryDataTypeEnum;


import java.util.List;

public class BehaviorCategoryConstant {

    public final static List<String> BEHAVIOR_CATEGORY = Lists.newArrayList(
            BehaviorCategoryDataTypeEnum.ATOMIC_BEHAVIOR_NODE.name(), // 原子行为节点
            BehaviorCategoryDataTypeEnum.ATOMIC_CONDITION.name(), // 原子条件节点
            BehaviorCategoryDataTypeEnum.ACTIVITY_DIAGRAM_NODE.name(), // 活动图动作节点
            BehaviorCategoryDataTypeEnum.ACTIVITY_DIAGRAM_CONDITION.name(), // 活动图条件节点
            BehaviorCategoryDataTypeEnum.STATE_MACHINE_NODE.name(), // 状态机节点
            BehaviorCategoryDataTypeEnum.STATE_MACHINE_CONDITION.name()); // 状态机条件节点
}
