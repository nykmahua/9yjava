package com.vire.code.base.annotation;

import java.lang.annotation.*;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/4 9:42
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD})
public @interface ExcelTitle {
    /**
     * 标题所在列
     */
    int column() default -1;

    /**
     * 标题名称,当名称能匹配到唯一一列时，使用名称
     */
    String name() default "";
}
