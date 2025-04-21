package com.vire.code.scenario.scenario.enums;

/**
 * 区域类型枚举
 *
 * @author vire
 * @description:
 * @date 2021/5/23 17:29
 */
public enum AreaTypeEnum {


    ZERO(0,"圆柱体"),

    ONE(1,"椭圆柱体"),
    TWO(2,"多边体");

    AreaTypeEnum(Integer code, String name){
        this.code = code;
        this.name = name;
    }

    /**
     * 参数模型层级code
     */
    private Integer code;

    /**
     * 参数模型层级名称
     */
    private String name;

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
