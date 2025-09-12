package com.vire.code.scenario.module.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ModelTypeTreeVo extends ModelTypeVo {

    @ApiModelProperty("模型")
    private List<ModelVo> models;

}