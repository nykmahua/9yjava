package com.vire.code.minio.entity.enums;

/**
 * @author liaojc
 * @date 2024/4/7 11:23
 */
public enum VersionNum {

    DEFAULT("1.0.0", "默认版本");

    VersionNum(String code, String msg) {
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
