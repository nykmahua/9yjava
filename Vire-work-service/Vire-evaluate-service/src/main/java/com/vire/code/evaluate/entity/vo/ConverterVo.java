package com.vire.code.evaluate.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import lombok.Data;

/**
 * <p>
 * 数据转换器Vo类
 * </p>
 *
 * @author hefs@vire.cn
 * @since 2025-11-11 19:21:06
 */
@Data
@ApiModel(value = "ConverterVo", description = "数据转换器Vo类")
public class ConverterVo {

    /**
     * 主键
     */
    @ApiModelProperty("主键")
    private Long id;

    /**
     * 名称
     */
    @ApiModelProperty("名称")
    private String name;

    /**
     * 转换脚本
     */
    @ApiModelProperty("转换脚本")
    private String script;

}
