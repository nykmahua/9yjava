package com.vire.code.task.enums;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/11 11:09
 */
public enum TaskGroupEnum {

    MODEL_CON_TASK(0, "模型建模任务", Arrays.asList()),
    SCENARIO_EDIT_TASK(1, "想定编辑任务", Arrays.asList(3)),
    SIMULATION_RUN_TASK(2, "仿真运行任务", Arrays.asList(1, 2)),
    SIMULATION_REVIEW_TASK(3, "仿真回放任务", Arrays.asList()),
    CAPABILITY_EVALUATE_TASK(4, "效能评估任务", Arrays.asList()),
    BATCH_SIMULATION_TASK(5, "大样本仿真运行任务", Arrays.asList(0)),
    ;
    private int code;
    private String desc;

    private List<Integer> typeList;

    TaskGroupEnum(int code, String desc, List<Integer> typeList) {
        this.code = code;
        this.desc = desc;
        this.typeList = typeList;
    }

    public List<Integer> getTypeList() {
        return typeList;
    }

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static List<Integer> getList(Integer code) {
        for (TaskGroupEnum taskGroupEnum : values()) {
            if (taskGroupEnum.code == code) {
                return taskGroupEnum.getTypeList();
            }
        }
        return Collections.emptyList();
    }

}
