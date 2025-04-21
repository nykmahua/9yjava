package com.vire.code.scenario.scenario.rmi;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/29 20:33
 */
@Retention(RetentionPolicy.RUNTIME)
public @interface LoadLib {
    /**
     * 加载的动态库名称
     */
    String libName();

    /**
     * 是否记录日志时间
     */
    boolean logTime() default true;

    /**
     * 是否按nativeId同步接口，默认为接口第一个int参数
     */
    boolean syncLib() default true;
}
