package com.vire.code.scenario.module.entity.vo;

import com.vire.code.scenario.module.entity.model.ModelParam;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ModelVo {

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("类型")
    private String type;

    @ApiModelProperty("模板")
    private String template;

    @ApiModelProperty("类型ID")
    private Long typeId;

    @ApiModelProperty("描述")
    private String description;

    @ApiModelProperty("参数")
    private List<ModelParamVo> params;

}