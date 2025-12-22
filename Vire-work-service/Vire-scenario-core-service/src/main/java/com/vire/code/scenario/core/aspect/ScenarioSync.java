package com.vire.code.scenario.core.aspect;


import java.lang.annotation.*;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface ScenarioSync {

    /**
     * 取值表达式
     * @return 想定编辑 ID
     */
    String value() default "scenarioEditId";
}
