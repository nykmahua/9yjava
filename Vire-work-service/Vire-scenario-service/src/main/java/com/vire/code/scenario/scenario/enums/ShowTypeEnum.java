package com.vire.code.scenario.scenario.enums;

/**
 * 区域类型枚举
 *
 * @author vire
 * @description:
 * @date 2021/5/23 17:29
 */
public enum ShowTypeEnum {


    ZERO(0,"当前平台"),
    ONE(1,"红方"),
    TWO(2,"蓝方"),
    THIRD(3,"所有");

    ShowTypeEnum(Integer code, String name){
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

    public static String getNameByCode(Integer code) {
        if (ZERO.code.equals(code)){
            return ZERO.name;
        } else if (ONE.code.equals(code)) {
            return ONE.name;
        } else if (TWO.code.equals(code)) {
            return TWO.name;
        } else{
            return THIRD.name;
        }
    }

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
