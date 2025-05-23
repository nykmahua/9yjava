package com.vire.code.scenario.scenario.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ShortcutLocationDTO {

    private Long id;

    private Long locationId;

    @ApiModelProperty(value = "名称")
    private String name;

    // 111, 222, 222
    @ApiModelProperty(value = "镜头位置")
    private String position;

    @ApiModelProperty(value = "俯仰角")
    private String pitch;
    @ApiModelProperty(value = "方位角")
    private String heading;
    @ApiModelProperty(value = "滚转角")
    private String roll;
    // CTRL + 1
    @ApiModelProperty(value = "快捷键组合")
    private String shortcutKey;

    @ApiModelProperty(value = "经度")
    private String lon;

    @ApiModelProperty(value = "纬度")
    private String lat;

    @ApiModelProperty(value = "海拔高度")
    private String alt;
}
