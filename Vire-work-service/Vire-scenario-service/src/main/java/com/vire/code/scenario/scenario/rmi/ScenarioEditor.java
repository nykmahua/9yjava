package com.vire.code.scenario.scenario.rmi;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/29 20:33
 */
@Retention(RetentionPolicy.RUNTIME)
public @interface ScenarioEditor {
    /**
     * 全局同步
     */
    boolean sync() default false;

    /**
     * 移除想定锁
     */
    boolean removeNativeCache() default false;
}
