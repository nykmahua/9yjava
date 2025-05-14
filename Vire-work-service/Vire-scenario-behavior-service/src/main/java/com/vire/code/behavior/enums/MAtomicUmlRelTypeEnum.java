package com.vire.code.behavior.enums;


import lombok.Getter;

import java.util.HashMap;

/**
 * uml图关联类型枚举
 */
@Getter
public enum MAtomicUmlRelTypeEnum {

    MODEL_CATEGORY(1, "模型类型"),

    MODEL(2, "模型"),;


    private static HashMap<String, MAtomicUmlRelTypeEnum> map = new HashMap<>(16);

    static {
        for (MAtomicUmlRelTypeEnum value : MAtomicUmlRelTypeEnum.values()) {
            map.put(value.getDesc(), value);
        }
    }


    private String desc;

    private Integer code;

    MAtomicUmlRelTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static MAtomicUmlRelTypeEnum of(String desc){
        return map.get(desc);
    }
}
