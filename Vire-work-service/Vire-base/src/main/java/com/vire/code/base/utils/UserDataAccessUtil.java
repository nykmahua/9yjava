package com.vire.code.base.utils;

import com.vire.code.exception.ServiceException;

/**
 * 训练和评估数据按当前登录用户校验归属，不接受请求参数指定数据所属用户。
 */
public final class UserDataAccessUtil {

    private UserDataAccessUtil() {
    }

    public static Long currentUserId() {
        Long userId = LoginUtil.currentUserId();
        if (userId == null || userId <= 0) {
            throw new ServiceException("未获取到当前登录用户");
        }
        return userId;
    }

    public static void requireOwner(Long ownerId, String resourceName) {
        if (!currentUserId().equals(ownerId)) {
            throw new ServiceException("无权访问其他用户的" + resourceName);
        }
    }
}
