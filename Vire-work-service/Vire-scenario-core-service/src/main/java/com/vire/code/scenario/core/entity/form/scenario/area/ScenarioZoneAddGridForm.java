package com.vire.code.scenario.core.entity.form.scenario.area;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@ApiModel(value = "按网格添加区域的请求参数")
@Data
public class ScenarioZoneAddGridForm {
    @ApiModelProperty(value = "区域名称前缀", required = true)
    @NotBlank(message = "区域名称前缀不能为空")
    private String zoneNamePrefix = "";

    @ApiModelProperty(value = "网格左上角的坐标点")
    @NotNull(message = "网格左上角的坐标点不能为空")
    private Point leftPoint;
    @ApiModelProperty(value = "网格长度, 单位都用m")
    @NotNull(message = "网格长度不能为空")
    private Double cellLength;
    @ApiModelProperty(value = "横轴的网格数")
    @NotNull(message = "横轴的网格数不能为空")
    private Integer xaxisCount;
    @ApiModelProperty(value = "纵轴的网格数")
    @NotNull(message = "纵轴的网格数不能为空")
    private Integer yaxisCount;

    @ApiModelProperty(value = "最小高度", example = "10 meters")
    private String maximum_altitude;
    @ApiModelProperty(value = "最大高度", example = "10 meters")
    private String minimum_altitude;
    @ApiModelProperty(value = "方位角", example = "10 degrees")
    private String heading;
    @ApiModelProperty(value = "填充颜色", example = "180 200 60 128")
    private String fill_color;
    @ApiModelProperty(value = "边界颜色", example = "180 200 60 128")
    private String line_color;

    @Data
    public static class Point {
        private Double longitude;
        private Double latitude;
    }

    private Long scenarioId;
}
