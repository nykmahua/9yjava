package com.vire.code.scenario.module.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/22 9:28
 */
@Data
@ApiModel(value = "模型文件夹解析的平台模型信息")
public class ModelParseInfoVo {

    @ApiModelProperty(value = "文件名称")
    private String filePath;

    @ApiModelProperty(value = "平台名称")
    private String name;

    @ApiModelProperty(value = "平台类型")
    private String spatialDomain;

    @ApiModelProperty(value = "模型类型, 0平台模型, 2行为模型, 3组件模型")
    private Integer category;

    @ApiModelProperty(value = "依赖于当前模型的模型列表")
    private List<String> dependBy;
    @ApiModelProperty(value = "当前模型依赖的模型列表")
    private List<String> dependOn;

}