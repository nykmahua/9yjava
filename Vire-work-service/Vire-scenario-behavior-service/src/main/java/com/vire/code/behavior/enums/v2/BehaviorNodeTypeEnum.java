package com.vire.code.behavior.enums.v2;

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
    ROOT(0,"root节点",""),

    // 逻辑节点
    PARALLEL(1,"并行节点","parallel"),
    SEQUENCE(2,"顺序节点","sequence"),
    SELECTOR(3,"选择节点","selector"),
    INVERTER(4,"逆变节点",""),
    REPEATER(5,"重复节点",""),
    NEGATOR(6,"否定节点",""),
    SUCCEEDER(7,"成功节点",""),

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
}
