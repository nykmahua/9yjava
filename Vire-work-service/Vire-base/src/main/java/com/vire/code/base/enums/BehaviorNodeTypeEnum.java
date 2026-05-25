package com.vire.code.base.enums;

import com.vire.code.base.constants.DefaultBehaviorPathConstant;
import com.vire.code.exception.ServiceException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Objects;

/**
 * 行为节点类型枚举
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum BehaviorNodeTypeEnum {

    // 顶级节点
    ROOT(0,"root节点","advanced_behavior_tree"),

    // 逻辑节点
    PARALLEL(1,"并行节点","parallel"),
    SEQUENCE(2,"顺序节点","sequence"),
    SELECTOR(3,"选择节点","selector"),
    INVERTER(4,"逆变节点","decorator inverter"),
    REPEATER(5,"重复节点","decorator repeater"),
    NEGATOR(6,"否定节点","decorator negator"),
    SUCCEEDER(7,"成功节点","decorator succeeder"),
    MEMORY_SELECTION(10,"记忆选择节点","selector_with_memory"),
    MEMORY_SEQUENCE(11,"记忆顺序节点","sequence_with_memory"),

    // 类型为该节点时脚本从库里取
    NODE(9,"节点",""),
    ;

    private Integer code;
    private String info;
    private String script;

    public static String getScript(Integer code) {
        for (BehaviorNodeTypeEnum value : values()) {
            if (Objects.equals(value.getCode(), code)) {
                return value.getScript();
            }
        }
        throw new ServiceException("节点脚本不存在");
    }

    public static Integer getCode(String script) {
        for (BehaviorNodeTypeEnum value : values()) {
            if (Objects.equals(value.getScript(),script)) {
                return value.getCode();
            }
        }
        throw new ServiceException("节点不存在");
    }

    public static String getInfo(Integer code) {
        for (BehaviorNodeTypeEnum value : values()) {
            if (Objects.equals(value.getCode(),code)) {
                return value.getInfo();
            }
        }
        throw new ServiceException("节点不存在");
    }

    /**
     * 是否逻辑节点
     * @param code 节点
     * @return true | false
     */
    public static boolean isLogicalNode(Integer code) {
        return PARALLEL.getCode().equals(code) ||
                SEQUENCE.getCode().equals(code) ||
                SELECTOR.getCode().equals(code) ||
                INVERTER.getCode().equals(code) ||
                REPEATER.getCode().equals(code) ||
                NEGATOR.getCode().equals(code) ||
                SUCCEEDER.getCode().equals(code) ||
                MEMORY_SELECTION.getCode().equals(code) ||
                MEMORY_SEQUENCE.getCode().equals(code);
    }

    /**
     * 是否节点
     * @param code 节点
     * @return true | false
     */
    public static boolean isNode (Integer code) {
        return NODE.getCode().equals(code);
    }

    public static String getFullPath(Integer parentNodeType,String nodeName) {
        String script = getScript(parentNodeType);
        return DefaultBehaviorPathConstant.DEFAULT_BEHAVIOR_PATH_PREFIX + script + "_nodes/" + nodeName + ".txt";
    }
}
