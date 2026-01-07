package com.vire.code.scenario.core.entity.vo.scenario.platform;

import com.vire.code.scenario.core.entity.vo.scenario.component.ScenarioPlatformComponentParamVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ScenarioPlatformComponentVO {

    @ApiModelProperty(value = "组件ID")
    private Long id;

    @ApiModelProperty(value = "组件名称")
    private String componentName;

    @ApiModelProperty(value = "组件类型")
    private String componentType;

    @ApiModelProperty(value = "组件类型名称")
    private String componentTypeName;

    @ApiModelProperty(value = "属性列表")
    private List<ScenarioPlatformComponentParamVO> componentParameters;

}
