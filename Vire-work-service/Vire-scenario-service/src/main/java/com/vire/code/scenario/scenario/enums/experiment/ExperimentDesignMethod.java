package com.vire.code.scenario.scenario.enums.experiment;

/**
 * 实验方案设计方法
 *
 * @author limeijin@vire.cn
 * @since 2024/11/6 17:31
 */
public enum ExperimentDesignMethod {
    RANDOM_MULTI_SIMPLE,//大样本随机实验
    FULL, //全面设计、析因实验
    FULL_2K,//2^k实验设计
    FULL_3K,//田口实验设计
    RESPONSE_SURFACE,//响应曲面实验设计
    GRID, //网格设计
    LATIN_HYPER_CUBE, //拉丁超方实验设计

    FREE, //自由设计

    ;
}
