package com.vire.code.scenario.core.entity.vo.scenario.platform;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class PlatformComponentInfoVO {

    @ApiModelProperty(value = "平台组件集合")
    private List<PlatformComponentVO> platformComponents;

    private Component acousticSignature;

    private Component infraredSignature;

    private Component inherentContrast;

    private Component opticalSignature;

    private Component radarSignature;

    @Data
    public static class Component {

        private String defaultValue;

        private List valueList;

    }
}
