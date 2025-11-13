package com.vire.code.evaluate.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 原始数据项信息修改请求
 * </p>
 *
 * @author hefs@vire.cn
 * @since 2025-11-11 19:26:47
 */
@Data
@ApiModel(value = "OriginDataInfoModifyRequest", description = "原始数据项信息修改请求")
public class OriginDataInfoModifyRequest {

    /**
     * 名称
     */
    @ApiModelProperty(value = "名称", required = false)
    private String name;

    /**
     * 数据集ID
     */
    @ApiModelProperty(value = "数据集ID", required = false)
    private Long dataSetId;

}
