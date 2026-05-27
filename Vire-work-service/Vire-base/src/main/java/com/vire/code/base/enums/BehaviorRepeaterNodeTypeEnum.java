package com.vire.code.base.enums;

import com.vire.code.exception.ServiceException;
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
    DEFAULT_SCRIPT("-1","默认值","repeat 1","DEFAULT"),
    NUMBER_REPEAT("0","按次数重复","repeat %s","repeat"),
    TIME_REPEAT("1","按时间重复","for %s %s","for"),
    REPEAT_UNTIL_SUCCESS("2","重复到成功","until_done","until_done"),
    ;

    private String code;
    private String description;
    private String script;
    private String compareValue;

    public static String getRepeaterNodeScript(String code,String firstValue,String lastValue) {
        if (NUMBER_REPEAT.getCode().equals(code)) {
            return String.format(NUMBER_REPEAT.getScript(),firstValue);
        } else if (TIME_REPEAT.getCode().equals(code)) {
            return String.format(TIME_REPEAT.getScript(),firstValue,lastValue);
        }
        return REPEAT_UNTIL_SUCCESS.getScript();
    }

    public static String compareScriptGetCode(String script) {

        for (BehaviorRepeaterNodeTypeEnum value : values()) {
            if (DEFAULT_SCRIPT.getCode().equals(value.getCode())) {
                continue;
            }
            if (value.getCompareValue().equals(script)) {
                return value.getCode();
            }
        }
        throw new ServiceException("获取重复节点类型失败");
    }

}
