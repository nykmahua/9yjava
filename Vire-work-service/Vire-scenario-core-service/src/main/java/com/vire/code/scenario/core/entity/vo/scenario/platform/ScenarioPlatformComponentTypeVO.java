package com.vire.code.scenario.core.entity.vo.scenario.platform;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 组件类型 VO
 */

@Data
public class ScenarioPlatformComponentTypeVO {

    @ApiModelProperty(value = "通信组件类型")
    private List<String> commTypeList;

    @ApiModelProperty(value = "燃料组件类型")
    private List<String> fuelTypeList;

    @ApiModelProperty(value = "移动组件类型")
    private List<String> moverTypeList;

    @ApiModelProperty(value = "处理器组件类型")
    private List<String> processorTypeList;

    @ApiModelProperty(value = "传感器组件类型")
    private List<String> sensorTypeList;

    @ApiModelProperty(value = "武器组件类型")
    private List<String> weaponTypeList;

    private Boolean destructible = Boolean.TRUE;
}
