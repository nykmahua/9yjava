package com.vire.code.scenario.module.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "三维模型")
public class Model3DVo {
    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("分类")
    private String category;

    @ApiModelProperty("三维模型URL")
    private String model3dUrl;

    @ApiModelProperty("缩略图URL")
    private String thumbnailUrl;
}
