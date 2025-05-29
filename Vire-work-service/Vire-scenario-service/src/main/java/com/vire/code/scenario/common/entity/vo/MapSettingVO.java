package com.vire.code.scenario.common.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 地图的设置
 */
@Data
public class MapSettingVO {

    // 111, 222, 222
    @ApiModelProperty(value = "镜头位置")
    @NotBlank(message = "镜头位置不能为空")
    private String position;

    @ApiModelProperty(value = "俯仰角")
    private String pitch;
    @ApiModelProperty(value = "方位角")
    private String heading;
    @ApiModelProperty(value = "滚转角")
    private String roll;
}
