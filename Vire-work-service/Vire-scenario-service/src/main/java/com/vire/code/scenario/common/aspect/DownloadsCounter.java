package com.vire.code.scenario.common.aspect;

import java.lang.annotation.*;

@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Inherited
@Documented
public @interface DownloadsCounter {
    String bisFieldName();

    int type();
}
