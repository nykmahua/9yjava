package com.vire.code.base.enums;

import cn.hutool.core.util.ObjectUtil;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.constants.DefaultBehaviorPathConstant;
import com.vire.code.base.feign.entity.vo.BehaviorScriptJSONVO;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.exception.ServiceException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 行为节点类型枚举
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum BehaviorNodeTypeEnum {

    // 顶级节点
    ROOT(0,"root节点","advanced_behavior_tree",""),

    // 逻辑节点
    PARALLEL(1,"并行节点","parallel","parallel"),
    SEQUENCE(2,"顺序节点","sequence","sequence"),
    SELECTOR(3,"选择节点","selector","selector"),
    INVERTER(4,"逆变节点","decorator inverter","decorator_inverter"),
    REPEATER(5,"重复节点","decorator repeater","decorator_repeater"),
    NEGATOR(6,"否定节点","decorator negator","decorator_negator"),
    SUCCEEDER(7,"成功节点","decorator succeeder","decorator_succeeder"),
    MEMORY_SELECTION(10,"记忆选择节点","selector_with_memory","selector_with_memory"),
    MEMORY_SEQUENCE(11,"记忆顺序节点","sequence_with_memory","sequence_with_memory"),

    // 类型为该节点时脚本从库里取
    NODE(9,"节点","",""),
    ;

    private Integer code;
    private String info;
    private String script;
    private String fileName;

    public static String getScript(Integer code) {
        for (BehaviorNodeTypeEnum value : values()) {
            if (Objects.equals(value.getCode(), code)) {
                return value.getScript();
            }
        }
        throw new ServiceException("节点脚本不存在");
    }

    public static String getFileName(Integer code) {
        for (BehaviorNodeTypeEnum value : values()) {
            if (Objects.equals(value.getCode(),code)) {
                return value.getFileName();
            }
        }
        throw new ServiceException("节点不存在");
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
        String script = getFileName(parentNodeType);
        return DefaultBehaviorPathConstant.DEFAULT_BEHAVIOR_PATH_PREFIX + script + "_nodes/" + nodeName + ".txt";
    }

    /**
     * 拼接重复节点脚本
     * @param script 脚本
     * @param nodeType 节点类型
     * @param variables 变量
     * @return
     */
    public static String handlerRepeaterNodeScript(String script, Integer nodeType, List<BehaviorScriptJSONVO.BehaviorVariable> variables) {
        // 非重复节点返回
        if (!BehaviorNodeTypeEnum.REPEATER.getCode().equals(nodeType)) {
            return script;
        }
        Map<String, BehaviorScriptJSONVO.BehaviorVariable> paramNameMap = CollUtils.listToMap(variables, BehaviorScriptJSONVO.BehaviorVariable::getParamName);
        BehaviorScriptJSONVO.BehaviorVariable type = paramNameMap.get("repeater_type");
        if (ObjectUtil.isNull(type)) {
            return script + CommonConstants.SPACE + BehaviorRepeaterNodeTypeEnum.DEFAULT_SCRIPT.getScript();
        }

        String repeaterTypeParam = type.getParamValue();

        String repeaterValue = null;
        if (paramNameMap.containsKey("repeater_value")) {
            BehaviorScriptJSONVO.BehaviorVariable repeaterValueParam = paramNameMap.get("repeater_value");
            repeaterValue = repeaterValueParam.getParamValue();
        }


        String repeaterUnit = null;
        if (paramNameMap.containsKey("repeater_unit")) {
            BehaviorScriptJSONVO.BehaviorVariable repeaterUnitParam = paramNameMap.get("repeater_unit");
            repeaterUnit = repeaterUnitParam.getParamValue();
        }
        String repeaterNodeScript = BehaviorRepeaterNodeTypeEnum.getRepeaterNodeScript(repeaterTypeParam, repeaterValue, repeaterUnit);
        return script + CommonConstants.SPACE + repeaterNodeScript;
    }
}
