package com.vire.code.base.enums;

import com.vire.code.exception.ServiceException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum BehaviorTypeEnum {

    BEHAVIOR("behavior","行为","WSF_SCRIPT_PROCESSOR",4),
    ;

    private String code;
    private String info;
    private String behaviorType;
    private Integer type;

    public static String getBehaviorTypeByCode(String code) {
        for (BehaviorTypeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value.getBehaviorType();
            }
        }
        throw new ServiceException("行为类型转换失败");
    }

    public static Integer getTypeByCode(String code) {
        for (BehaviorTypeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value.getType();
            }
        }
        throw new ServiceException("行为类型转换失败");
    }
}
