package com.vire.code.evaluate.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * <p>
 * 数据转换器创建请求
 * </p>
 *
 * @author hefs@vire.cn
 * @since 2025-11-11 19:21:06
 */
@Data
@ApiModel(value = "ConverterCreateRequest", description = "数据转换器创建请求")
public class ConverterCreateRequest {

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
