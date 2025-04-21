package com.vire.code.user.constants;

import com.vire.code.exception.ErrorType;

/**
 * 用户异常码暂定从50000开始
 *
 * @author liaojc
 * @date 2024/8/26 13:54
 */
public enum UserErrorType implements ErrorType {
    USER_NOT_VALID(50001, "用户无效"),
    USER_NOT_EXIST(50002, "用户不存在")
    ;

    private Integer code;
    private String msg;

    private UserErrorType(Integer code, String msg) {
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
