package com.vire.code.user_auth_starter.annotation;

import java.lang.annotation.*;

/**
 * @author liaojc
 * @date 2024/8/22 18:30
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Repeatable(HasPermission.HasPermissions.class)
public @interface HasPermission {

    // 权限列表
    String permission() default "";

    String method() default "";

    @Target({ElementType.METHOD})
    @Retention(RetentionPolicy.RUNTIME)
    @Documented
    public @interface HasPermissions {
        HasPermission[] value();
    }
}
