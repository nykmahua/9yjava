package com.vire.code.scenario.core.entity.vo.scenario.area;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.vire.code.scenario.core.entity.vo.scenario.Point;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ScenarioAreaPlanVO {

    @ApiModelProperty(value = "区域规划ID")
    private Long id;

    private boolean latLonCord = Boolean.TRUE;

    @ApiModelProperty(value = "填充颜色")
    private Color fill_color;

    @ApiModelProperty(value = "边界颜色")
    private Color line_color;

    @ApiModelProperty(value = "最大高度")
    private String maximum_altitude;

    @ApiModelProperty(value = "最小高度")
    private String minimum_altitude;

    @ApiModelProperty(value = "方位角")
    private String heading;

    @ApiModelProperty(value = "边界点")
    private List<Point> pointLists;

    private Point position;

    @ApiModelProperty(value = "中心经度")
    private BigDecimal position_lat;

    @ApiModelProperty(value = "中心纬度")
    private BigDecimal position_lon;

    private String reference_platform;

    @ApiModelProperty(value = "区域名称")
    private String zoneName;

    @ApiModelProperty(value = "区域类型")
    private String zoneType;

    /**
     * 起始角度
     */
    @ApiModelProperty(value = "起始角度")
    private String start_angle;

    /**
     * 终止角度
     */
    @ApiModelProperty(value = "终止角度")
    private String end_angle;

    @ApiModelProperty(value = "横轴长度")
    private String lateral_axis;

    @ApiModelProperty(value = "纵轴长度")
    private String longitudinal_axis;

    @ApiModelProperty(value = "最大半径")
    private String maximum_radius;

    @ApiModelProperty(value = "最小半径")
    private String minimum_radius;

    @Data
    public static class Color {

        @JsonProperty("A")
        private String A;

        @JsonProperty("B")
        private String B;

        @JsonProperty("G")
        private String G;

        @JsonProperty("R")
        private String R;
    }
}
