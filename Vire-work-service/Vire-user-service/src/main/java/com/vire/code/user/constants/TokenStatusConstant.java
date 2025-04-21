package com.vire.code.user.constants;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/10 17:57
 */
public interface TokenStatusConstant {

    /**
     * token正常
     */
    Integer COMMON = 1;

    /**
     * token被异地登录下线
     */
    Integer LOGOUT_BY_OTHER = 2;

    /**
     * token正常退出
     */
    Integer LOGOUT_COMMON = 3;
}
