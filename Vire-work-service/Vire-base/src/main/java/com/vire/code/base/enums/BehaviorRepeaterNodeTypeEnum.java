package com.vire.code.base.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 重复节点类型枚举
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum BehaviorRepeaterNodeTypeEnum {

    NUMBER_REPEAT("0","按次数重复","repeat %s"),
    TIME_REPEAT("1","按时间重复","for %s %s"),
    REPEAT_UNTIL_SUCCESS("2","重复到成功","until_done"),
    ;

    private String code;
    private String description;
    private String script;

    public static String getRepeaterNodeScript(String code,String firstValue,String lastValue) {
        if (NUMBER_REPEAT.getCode().equals(code)) {
            return String.format(NUMBER_REPEAT.getScript(),firstValue);
        } else if (TIME_REPEAT.getCode().equals(code)) {
            return String.format(TIME_REPEAT.getScript(),firstValue,lastValue);
        }
        return REPEAT_UNTIL_SUCCESS.getScript();
    }

}
