package com.vire.code.scenario.core.entity.vo.scenario.platform;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ScenarioPlatformComponentInfoVO {

    @ApiModelProperty(value = "平台组件集合")
    private List<ScenarioPlatformComponentVO> platformComponents = new ArrayList<>();

    private Component acousticSignature = new Component();

    private Component infraredSignature = new Component();

    private Component inherentContrast = new Component();

    private Component opticalSignature = new Component();

    private Component radarSignature = new Component();

    private Boolean destructible = Boolean.TRUE;

    @Data
    public static class Component {

        private String defaultValue = "";

        private List valueList = new ArrayList();

    }
}
