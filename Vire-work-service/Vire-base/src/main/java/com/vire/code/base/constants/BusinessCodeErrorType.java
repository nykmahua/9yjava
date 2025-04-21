package com.vire.code.base.constants;

import com.vire.code.exception.ErrorType;

/**
 * @author luohuanran@vire.cn
 * @date 2025/1/9 17:04
 */
public enum BusinessCodeErrorType implements ErrorType {

    WARN(BusinessCodeConstants.WARN_CODE, "警告"),
    ;

    private final Integer code;
    private final String msg;

    BusinessCodeErrorType(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    @Override
    public Integer getCode() {
        return code;
    }

    @Override
    public String getMsg() {
        return msg;
    }
}
