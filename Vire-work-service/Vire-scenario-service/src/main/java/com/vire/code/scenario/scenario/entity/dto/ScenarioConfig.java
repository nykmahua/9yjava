package com.vire.code.scenario.scenario.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ScenarioConfig {

    @ApiModelProperty(value = "显示配置")
    private DisplayConfig display;

    @Data
    public static class DisplayConfig {

        @ApiModelProperty(value = "雷达样式")
        private List<RadarStyle> radarStyles;

    }

    @Data
    public static class RadarStyle {

        @ApiModelProperty(value = "样式名称")
        private String mode;

        @ApiModelProperty(value = "面样式")
        private Style polygon;

        @ApiModelProperty(value = "线样式")
        private Style line;

        @ApiModelProperty(value = "投影样式")
        private Style projection;

        @Data
        public static class Style {

            @ApiModelProperty(value = "是否显示")
            private boolean show;

            @ApiModelProperty(value = "颜色")
            private String color;

        }
    }


}
