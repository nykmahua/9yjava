package com.vire.code.user.utils;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/10 16:59
 */
public class UserUtil {

    private static final String ADMIN_USER_NAME = "admin";

    public static boolean isAdmin(String username) {
        return ADMIN_USER_NAME.equals(username);
    }
}
