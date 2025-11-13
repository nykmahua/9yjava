package com.vire.code.evaluate.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 原始数据集创建请求
 * </p>
 *
 * @author hefs@vire.cn
 * @since 2025-11-11 19:26:47
 */
@Data
@ApiModel(value = "OriginDataSetCreateRequest", description = "原始数据集创建请求")
public class OriginDataSetCreateRequest {

    /**
     * 名称
     */
    @ApiModelProperty(value = "名称", required = false)
    private String name;

}
