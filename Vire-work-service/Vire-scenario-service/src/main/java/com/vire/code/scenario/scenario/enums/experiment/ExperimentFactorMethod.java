package com.vire.code.scenario.scenario.enums.experiment;

/**
 * 因子水平设计方法
 *
 * @author limeijin@vire.cn
 * @since 2024/11/6 17:58
 */
public enum ExperimentFactorMethod {
    //普通因子
    NONE,
    /**
     * 等间隔相对设计
     */
    EQUAL_INTERVAL_DESIGN,
    /**
     * 等间隔均匀设计
     */
    UNIFORM_INTERVAL_DESIGN,
    /**
     * 自由设计
     */
    FREE;
}
