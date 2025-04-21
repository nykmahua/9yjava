package com.vire.code.scenario.scenario.enums;

/**
 * 区域类型枚举
 *
 * @author vire
 * @description:
 * @date 2021/5/23 17:29
 */
public enum ForceUnitTypeEnum {


    FALSE(false,"指挥链兵力"),

    TRUE(true,"想定兵力");

    ForceUnitTypeEnum(Boolean code, String name){
        this.code = code;
        this.name = name;
    }

    /**
     * 参数模型层级code
     */
    private Boolean code;

    /**
     * 参数模型层级名称
     */
    private String name;

    public Boolean getCode() {
        return code;
    }

    public void setCode(Boolean code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
