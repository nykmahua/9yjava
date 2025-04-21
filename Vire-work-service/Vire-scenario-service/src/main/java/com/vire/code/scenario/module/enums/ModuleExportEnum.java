package com.vire.code.scenario.module.enums;

/**
 * @author liaojc
 * @date 2024/4/12 15:31
 */
public enum ModuleExportEnum {

    PATH("\\ewxmodule\\platforms\\", "导出路径"),
    EXTENSION(".txt", "拓展名");

    ModuleExportEnum(String code, String msg) {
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
