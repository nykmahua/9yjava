package com.vire.code.scenario.module.enums;

/**
 * 模型匹配要忽略的参数
 *
 * @author liaojc
 * @date 2024/4/10 15:09
 */
public enum ModuleFieldIgnoreName {

    ONE("1", "忽略参数名为1的");

    ModuleFieldIgnoreName(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    private final String code;
    private final String msg;

    public String getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
