package com.vire.code.scenario.core.entity.form.scenario.area;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class ScenarioAreaPlanAddForm {

    @ApiModelProperty(value = "想定ID",required = true)
    @NotNull(message = "想定ID不能为空")
    private Long scenarioId;

    @ApiModelProperty(value = "区域名称",required = true)
    @NotBlank(message = "区域名称不能为空")
    private String zoneName;

    @ApiModelProperty(value = "区域类型",required = true)
    private String zoneType;

    @ApiModelProperty(value = "中心经度")
    private String positionLon;

    @ApiModelProperty(value = "中心纬度")
    private String positionLat;

    @ApiModelProperty(value = "最小半径")
    private String minimumRadius;

    @ApiModelProperty(value = "最大半径")
    private String maximumRadius;

    @ApiModelProperty(value = "起始角度")
    private String startAngle;

    @ApiModelProperty(value = "终止角度")
    private String stopAngle;

    @ApiModelProperty(value = "横轴长度")
    private String lateralAxis;

    @ApiModelProperty(value = "纵轴长度")
    private String longitudinalAxis;

    @ApiModelProperty(value = "最小高度")
    private String minimumAltitude;

    @ApiModelProperty(value = "最大高度")
    private String maximumAltitude;

    @ApiModelProperty(value = "方位角")
    private String heading;

    @ApiModelProperty(value = "填充颜色",required = true)
    private String fillColor;

    @ApiModelProperty(value = "边界颜色",required = true)
    private String lineColor;

    @ApiModelProperty(value = "边界点")
    private List<Point> pointLists;

    @Data
    public static class Point {

        @ApiModelProperty(value = "经度")
        private String longitude;

        @ApiModelProperty(value = "纬度")
        private String latitude;


    }
}
