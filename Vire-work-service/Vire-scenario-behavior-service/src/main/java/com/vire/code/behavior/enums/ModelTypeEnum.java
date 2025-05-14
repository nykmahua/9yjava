package com.vire.code.behavior.enums;

import lombok.Getter;

import java.util.HashMap;

/**
 * 模型类型
 * @author vire
 * @description:
 * @date 2024/8/7 16:37
 */
@Getter
public enum ModelTypeEnum {


    COMM("传感器组件", "comms"),

    WEAPON("武器组件", "weapon"),

    MOVER("运动组件", "movers"),

    FUEL("燃油组件", "fuels"),

    SENSOR("传感器组件", "sensors"),

    PROCESSOR("处理器组件", "processors"),

    PLATFORM("平台", "platforms"),

    SIGNATURES("特性组件", "signatures"),

    ER("电子侦察组件", "er"),

    EI("电子干扰组件", "ei"),

    W("武器组件", "w"),

    C("通信组件", "c"),

    R("雷达组件", "r"),


    ;

    private static HashMap<String, ModelTypeEnum> map = new HashMap<>(16);

    static {
        for (ModelTypeEnum value : ModelTypeEnum.values()) {
            map.put(value.getDesc(), value);
        }
    }


    private String desc;

    private String distName;

    ModelTypeEnum(String desc, String distName) {
        this.desc = desc;
        this.distName = distName;
    }

    public static ModelTypeEnum of(String desc){
        return map.get(desc);
    }

    /**
     * 模糊查询
     * @param desc
     * @return
     */
    public static String like(String desc){
        for (ModelTypeEnum modelTypeEnum : ModelTypeEnum.values()) {
            if (desc.contains(modelTypeEnum.getDesc())){
                return modelTypeEnum.getDistName();
            }
        }

        return null;
    }
}
