package com.vire.code.scenario.module.entity.vo.literature;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class LiteratureRelevanceVO {

    @ApiModelProperty(value = "模型ID")
    private Long modelId;

    @ApiModelProperty(value = "模型名称")
    private String modelName;
}
