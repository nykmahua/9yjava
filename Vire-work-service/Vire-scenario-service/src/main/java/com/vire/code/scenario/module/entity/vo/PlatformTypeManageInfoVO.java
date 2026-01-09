package com.vire.code.scenario.module.entity.vo;

import com.vire.code.base.entity.vo.ParameterVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class PlatformTypeManageInfoVO {

    @ApiModelProperty(value = "平台类型组件集合")
    private List<ComponentInfo> platformComponents = new ArrayList<>();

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

    @Data
    public static class ComponentInfo {

        @ApiModelProperty(value = "组件ID")
        private Long id;

        @ApiModelProperty(value = "组件名称")
        private String componentName;

        @ApiModelProperty(value = "组件类型")
        private String componentType;

        @ApiModelProperty(value = "组件类型名称")
        private String componentTypeName;

        @ApiModelProperty(value = "组件参数")
        private List<ParameterVO> componentParameters;
    }
}
