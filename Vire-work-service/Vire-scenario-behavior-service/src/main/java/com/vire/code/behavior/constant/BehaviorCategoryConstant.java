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

    public final static String END = "end_";

    public final static String ADVANCED_BEHAVIOR_TREE = "advanced_behavior_tree";
    public final static String END_ADVANCED_BEHAVIOR_TREE = END + ADVANCED_BEHAVIOR_TREE;

    public final static String CONTROL_NODE = "sequence|selector|parallel|selector_with_memory|sequence_with_memory|priority_selector|weighted_random|decorator inverter|decorator negator|decorator succeeder";

    public final static String SPECIAL_CONTROL_NODE = "decorator repeater";

    public final static String BEHAVIOR_NODE = "behavior_node";

    public final static String SCRIPT_VARIABLES = "script_variables";

    public final static String END_SCRIPT_VARIABLES = END + SCRIPT_VARIABLES;

    public final static String ADVANCED_BEHAVIOR = "advanced_behavior";

    public final static String END_ADVANCED_BEHAVIOR = END + ADVANCED_BEHAVIOR;
}
