package com.vire.code.base.constants;

import com.vire.code.exception.ErrorType;

/**
 * 用户异常码暂定从50000开始
 *
 * @author liaojc
 * @date 2024/8/26 13:54
 */
public enum AuthErrorType implements ErrorType {

    NO_TOKEN(AuthConstants.NO_TOKEN, "无token"),
    INVALID_TOKEN(AuthConstants.INVALID_TOKEN, "无效token"),
    TOKEN_EXPIRE(AuthConstants.TOKEN_EXPIRED, "token过期"),

    USER_NOT_EXIST(AuthConstants.USER_NOT_EXIST, "用户不存在"),

    USER_INVALID(AuthConstants.USER_INVALID, "用户无效"),

    PERMISSION_DENIED(AuthConstants.PERMISSION_DENIED, "权限拒绝"),

    OTHER_LANDING_LOGOUT(AuthConstants.OTHER_LANDING_LOGOUT, "当前账户在其他设备登录")

    ;

    private final Integer code;
    private final String msg;

    private AuthErrorType(Integer code, String msg) {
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
