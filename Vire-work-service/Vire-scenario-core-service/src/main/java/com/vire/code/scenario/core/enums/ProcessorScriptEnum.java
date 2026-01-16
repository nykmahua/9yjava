package com.vire.code.scenario.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 处理器脚本(导入excel使用，固定)
 */

@Getter
@AllArgsConstructor
public enum ProcessorScriptEnum {

    TASK_NAME("移动目标侦巡","edit advanced_behavior aircraft_take_off\n" +
            "         name 机场起飞\n" +
            "         script_variables\n" +
            "            time_of_take_off = $take_off_interval$;                   #起飞间隔时间(s)#\n" +
            "            plat_type_num.Set(\"$take_off_platform_type$\", $num$);          #起飞飞机类型和数量#\n" +
            "         end_script_variables \n" +
            "      end_advanced_behavior"),



    ;

    private final String taskName;

    private final String script;

    public static String getProcessorScript(String taskName) {
        for (ProcessorScriptEnum value : values()) {
            if (value.getTaskName().equals(taskName)) {
                return value.getScript();
            }
        }
        return null;
    }
}
