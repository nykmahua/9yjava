package com.vire.code.scenario.core.entity.vo.scenario.scenario;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 平台详情 VO
 */

@Data
public class ScenarioInfoVO {

    @ApiModelProperty(value = "高度")
    private String altitude;

    @ApiModelProperty(value = "高度参考")
    private String altitudeReference;

    @ApiModelProperty(value = "偏航角")
    private String heading;

    @ApiModelProperty(value = "图标")
    private String icon;

    @ApiModelProperty(value = "经度")
    private BigDecimal latitude;

    @ApiModelProperty(value = "纬度")
    private BigDecimal longitude;

    @ApiModelProperty(value = "平台名称")
    private String name;

    @ApiModelProperty(value = "俯仰角")
    private String pitch;

    @ApiModelProperty(value = "滚转角")
    private String roll;

    @ApiModelProperty(value = "阵营")
    private String side;

    @ApiModelProperty(value = "平台类型")
    private String platformType;

    public static class Component {

        private String name;

    }

}
