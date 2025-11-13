package com.vire.code.evaluate.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import lombok.Data;

/**
 * <p>
 * 原始数据Vo类
 * </p>
 *
 * @author hefs@vire.cn
 * @since 2025-11-11 19:26:47
 */
@Data
@ApiModel(value = "OriginDataVo", description = "原始数据Vo类")
public class OriginDataVo {

    /**
     * 主键
     */
    @ApiModelProperty("主键")
    private Long id;

    /**
     * 值
     */
    @ApiModelProperty("值")
    private String value;

    /**
     * 数据集ID
     */
    @ApiModelProperty("数据集ID")
    private Long dataSetId;

    /**
     * 数据项ID
     */
    @ApiModelProperty("数据项ID")
    private Long dataInfoId;

}
