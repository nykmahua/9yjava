package com.vire.code.user_auth_starter.constants;

/**
 * @author liaojc
 * @date 2024/8/26 16:33
 */
public interface CommonConstants {

    String[] EXCLUDE_URL = new String[]{
            "/doc.html",
            "/doc.html*",
            "/webjars/**",
            "/img.icons/**",
            "/favicon.ico",
            "/swagger-resources/**",
            "/**/v3/api-docs",
            "/**/v2/api-docs"
    };
}
