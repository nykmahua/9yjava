package com.vire.code.base.utils;

import cn.hutool.core.util.ObjectUtil;
import com.vire.code.base.entity.vo.UserInfoDto;

/**
 * @author liaojc
 * @date 2024/8/22 18:08
 */
public class LoginUtil {

    private static final ThreadLocal<Long> USER_CONTEXT = new ThreadLocal<>();
    private static final ThreadLocal<UserInfoDto> USER_INFO_CONTEXT = new ThreadLocal<>();

    public static void cacheUser(Long userId) {
        USER_CONTEXT.set(userId);
    }

    public static Long currentUserId() {
        return USER_CONTEXT.get();
    }

    public static void cacheUserInfo(UserInfoDto userInfo) {
        USER_INFO_CONTEXT.set(userInfo);
    }

    /**
     * 是否admin账户，超级管理员
     *
     * @return
     */
    public static Boolean isAdmin() {
        UserInfoDto userInfoDto = USER_INFO_CONTEXT.get();
        if (ObjectUtil.isNull(userInfoDto)) {
            return true;
        }
        return userInfoDto.isAdmin();
    }

    public static void remove() {
        USER_CONTEXT.remove();
        return;
    }
}
