package com.vire.code.scenario.module.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ModelVo {

    @ApiModelProperty("主键")
    private Long id;

    @JsonIgnore
    private String uuid;

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("类型")
    private String type;

    @ApiModelProperty("模板")
    private String template;

    @ApiModelProperty("类型ID")
    private Long typeId;

    @JsonIgnore
    private String typeUuid;

    @ApiModelProperty(value = "作者")
    private String author;

    @ApiModelProperty("描述")
    private String description;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @ApiModelProperty("参数")
    private List<ModelParamVo> params;

}