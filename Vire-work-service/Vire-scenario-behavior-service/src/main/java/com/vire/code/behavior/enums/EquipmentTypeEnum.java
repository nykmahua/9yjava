package com.vire.code.behavior.enums;

/**
 * 作战武器枚举类
 * @author vire
 * @description:
 * @date 2024/8/7 16:37
 */
public enum EquipmentTypeEnum {


    ELECTRIC(1, "敌电子作战"),

    NETWORK(2, "敌网络战"),

    FIRE(3, "火力打击"),

    SPECIAL(4, "特种破袭"),

    HEART(5, "敌心理战"),

    COMMUNICATION(10, "通信装备") ;

    private Integer code;

    private String msg;

    EquipmentTypeEnum(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }
}
