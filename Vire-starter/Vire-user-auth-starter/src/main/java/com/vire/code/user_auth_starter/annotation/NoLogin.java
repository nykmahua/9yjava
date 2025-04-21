package com.vire.code.user_auth_starter.annotation;

import java.lang.annotation.*;

/**
 * @author liaojc
 * @date 2024/8/22 17:56
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface NoLogin {
}
