package com.vire.code.scenario.core.entity.vo.scenario.platform;

import com.vire.code.base.entity.vo.ParameterVO;

import lombok.Data;
import lombok.EqualsAndHashCode;


@EqualsAndHashCode(callSuper = true)
@Data
public class ScenarioPlatformParamVO extends ParameterVO {

    private Long platformId;

}
