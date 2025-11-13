package com.vire.code.evaluate.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 数据转换器修改请求
 * </p>
 *
 * @author hefs@vire.cn
 * @since 2025-11-11 19:21:06
 */
@Data
@ApiModel(value = "ConverterModifyRequest", description = "数据转换器修改请求")
public class ConverterModifyRequest {

    /**
     * 名称
     */
    @ApiModelProperty(value = "名称", required = false)
    private String name;

    /**
     * 转换脚本
     */
    @ApiModelProperty(value = "转换脚本", required = false)
    private String script;

}
