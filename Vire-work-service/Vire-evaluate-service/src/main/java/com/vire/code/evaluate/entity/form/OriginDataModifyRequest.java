package com.vire.code.evaluate.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 原始数据修改请求
 * </p>
 *
 * @author hefs@vire.cn
 * @since 2025-11-11 19:26:47
 */
@Data
@ApiModel(value = "OriginDataModifyRequest", description = "原始数据修改请求")
public class OriginDataModifyRequest {

    /**
     * 值
     */
    @ApiModelProperty(value = "值", required = false)
    private String value;

    /**
     * 数据集ID
     */
    @ApiModelProperty(value = "数据集ID", required = false)
    private Long dataSetId;

    /**
     * 数据项ID
     */
    @ApiModelProperty(value = "数据项ID", required = false)
    private Long dataInfoId;

}
