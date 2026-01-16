package com.vire.code.scenario.core.entity.vo.scenario.route;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ScenarioRoutePlanImportVO {

    @ApiModelProperty(value = "路径名称")
    private String routeName;

    private Long platformId;

    @ApiModelProperty("经度")
    private BigDecimal longitude;

    @ApiModelProperty("纬度")
    private BigDecimal latitude;

    @ApiModelProperty(value = "高度")
    private String altitude;

    @ApiModelProperty(value = "速度")
    private String speed;
}
