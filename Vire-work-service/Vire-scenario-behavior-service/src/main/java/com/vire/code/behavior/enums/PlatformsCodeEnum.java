package com.vire.code.behavior.enums;

import lombok.Getter;

import java.util.HashMap;

@Getter
public enum PlatformsCodeEnum {

    COMM("空中平台", 1),

    WEAPON("地面平台", 2),

    MOVER("水面平台", 3),

    FUEL("水下平台", 4),

    SENSOR("武器平台", 5),

    PROCESSOR("太空平台", 6),

    ARMY("军种实体模型", 7),

    INFO("信息保障力量实体模型", 8),

    ER("电子侦察组件", 9),

    EI("电子干扰组件", 10),

    W("武器组件", 11),

    C("通信组件", 12),

    R("雷达组件", 13),
    ;

    private static HashMap<String, PlatformsCodeEnum> map = new HashMap<>(16);

    static {
        for (PlatformsCodeEnum value : PlatformsCodeEnum.values()) {
            map.put(value.getDesc(), value);
        }
    }


    private String desc;

    private Integer code;

    PlatformsCodeEnum(String desc, Integer code) {
        this.desc = desc;
        this.code = code;
    }

    public static PlatformsCodeEnum of(String desc){
        return map.get(desc);
    }



}
