package com.vire.code.scenario.core.entity.vo.scenario.component;

import com.vire.code.base.entity.vo.ParameterVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class ScenarioPlatformComponentParamVO extends ParameterVO {

    @ApiModelProperty(value = "组件ID")
    private Long componentId;

    @ApiModelProperty(value = "平台ID")
    private Long platformId;
}
