package com.vire.code.scenario.scenario.entity.vo;

import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;


@Data
@ApiModel(value = "作战状态图")
public class CombatStatusVO {

    @ApiModelProperty(value = "平台名称")
    private String platformName;

    @ApiModelProperty(value = "阵营")
    private String side;

    @ApiModelProperty(value = "纬度")
    private BigDecimal latitude;

    @ApiModelProperty(value = "经度")
    private BigDecimal longitude;

    @ApiModelProperty(value = "俯仰角")
    private String heading;

    @ApiModelProperty(value = "图标")
    private String icon;

    @ApiModelProperty(value = "滚转角")
    private String roll;

    @ApiModelProperty(value = "高度")
    private String altitude;

    @ApiModelProperty(value = "军标")
    private String symbol;

    @ApiModelProperty(value = "平台类型")
    private String platType;

    @ApiModelProperty("分类,海陆空天地")
    private String spatialDomain;

    @ApiModelProperty(value = "组件")
    private JsonNode componentList;
}
