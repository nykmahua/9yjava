package com.vire.code.base.constants;

import com.vire.code.exception.ErrorType;

/**
 * 用户异常码暂定从50000开始
 *
 * @author liaojc
 * @date 2024/8/26 13:54
 */
public enum LicenseErrorType implements ErrorType {

    NO_LICENSE(LicenseConstants.NO_LICENSE, "产品未激活，请激活后使用"),
    LICENSE_EXPIRED(LicenseConstants.LICENSE_EXPIRED, "产品过期，请激活后使用"),
    LICENSE_USER_MAX(LicenseConstants.LICENSE_USER_MAX, "用户数量超限"),

    LICENSE_LIMIT(LicenseConstants.LICENSE_COMMON, "License受限"),
    ;

    private final Integer code;
    private final String msg;

    private LicenseErrorType(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    @Override
    public Integer getCode() {
        return this.code;
    }

    @Override
    public String getMsg() {
        return this.msg;
    }
}
