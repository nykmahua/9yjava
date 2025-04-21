package com.vire.code.base.constants;

import java.util.Arrays;
import java.util.List;

/**
 * @author liaojc
 * @date 2024/8/30 11:34
 */
public interface AuthConstants {

    /**
     * 无token
     */
    Integer NO_TOKEN = 29001;

    /**
     * 无效token
     */
    Integer INVALID_TOKEN = 29001;

    /**
     * token过期
     */
    Integer TOKEN_EXPIRED = 29002;

    /**
     * 用户不存在
     */
    Integer USER_NOT_EXIST = 29101;
    /**
     * 用户无效/冻结
     */
    Integer USER_INVALID = 29102;
    /**
     * 权限拒绝
     */
    Integer PERMISSION_DENIED = 29201;

    /**
     * 异地登录导致下线
     */
    Integer OTHER_LANDING_LOGOUT = 29301;

    String X_CLIENT_TOKEN_USER = "x-client-token-user";

    List<Integer> unAuthorizedCodeList = Arrays.asList(
            NO_TOKEN,
            INVALID_TOKEN,
            TOKEN_EXPIRED,
            USER_NOT_EXIST,
            USER_INVALID,
            OTHER_LANDING_LOGOUT,
            LicenseConstants.NO_LICENSE,
            LicenseConstants.LICENSE_EXPIRED
    );

    static boolean needChangeStatusCodeToUnAuthorized(int code) {
        return unAuthorizedCodeList.contains(code);
    }


}
