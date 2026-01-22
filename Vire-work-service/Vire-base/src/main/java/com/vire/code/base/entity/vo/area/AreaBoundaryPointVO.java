package com.vire.code.base.entity.vo.area;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AreaBoundaryPointVO {

    private Long id;

    @ApiModelProperty("经度")
    private BigDecimal longitude;

    @ApiModelProperty("纬度")
    private BigDecimal latitude;

    @ApiModelProperty("顺序")
    private Integer sort;

    @ApiModelProperty("区域规划表ID")
    private Long areaPlanId;

    @ApiModelProperty("想定ID")
    private Long scenarioId;

    @ApiModelProperty(value = "版本ID")
    private Long versionId;
}
