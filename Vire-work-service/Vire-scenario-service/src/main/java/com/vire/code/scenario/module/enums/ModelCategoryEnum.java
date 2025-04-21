package com.vire.code.scenario.module.enums;

/**
 * 9=平台模型,12平台组件模型,10=实体模型,武器平台
 *
 * @author liaojc
 * @date 2024/4/11 15:08
 */
public enum ModelCategoryEnum {

    MODEL(9, "平台模型"),
    SUMODULES(12, "平台组件模型"),
    ENTITY(10, "实体模型"),
    WEAPON_MODEL(17, "武器平台");


    private final Integer code;
    private final String msg;

    ModelCategoryEnum(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
