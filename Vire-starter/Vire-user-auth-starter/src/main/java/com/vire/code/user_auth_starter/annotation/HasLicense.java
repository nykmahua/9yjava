package com.vire.code.user_auth_starter.annotation;

import com.vire.code.base.enums.ProductLimitEnum;

import java.lang.annotation.*;

/**
 * @author liaojc
 * @date 2024/8/22 18:30
 * 存在于productLimits中的一个才能放行
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Repeatable(HasLicense.HasLicenses.class)
public @interface HasLicense {

    ProductLimitEnum type();

    /**
     * 允许的解决方案codes
     * @return
     */
    int[] permissive() default {};

    /**
     * 禁止的解决方案codes
     * @return
     */
    int[] prohibition() default {};

    @Target({ElementType.METHOD})
    @Retention(RetentionPolicy.RUNTIME)
    @Documented
    public @interface HasLicenses {
        HasLicense[] value();
    }
}
