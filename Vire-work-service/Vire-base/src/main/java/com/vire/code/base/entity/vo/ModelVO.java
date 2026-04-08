package com.vire.code.base.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Data
public class ModelVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "平台类型集合")
    private List<PlatformType> platformTypeList;

    @ApiModelProperty(value = "组件集合")
    private List<PlatformTypeComponent> componentList;


    @Data
    public static class PlatformType implements Serializable{

        private static final long serialVersionUID = 1L;

        @ApiModelProperty(value = "平台类型ID")
        private Long id;

        @ApiModelProperty("名称")
        private String name;

        @ApiModelProperty(value = "类型")
        private String type;

        @ApiModelProperty(value = "图标")
        private String icon;

        @ApiModelProperty(value = "模板")
        private String template;

        @ApiModelProperty(value = "参数")
        private Map<String,String> params;

        @ApiModelProperty(value = "平台组件")
        private List<PlatformTypeComponent> components;

    }

    @Data
    public static class PlatformTypeComponent implements Serializable {

        private static final long serialVersionUID = 1L;

        private Long id;

        @ApiModelProperty("名称")
        private String name;

        @ApiModelProperty(value = "自定义名称")
        private String customName;

        @ApiModelProperty(value = "类型")
        private String type;

        @ApiModelProperty(value = "组件类型;区分推进器、传感器等")
        private String componentType;

        @ApiModelProperty(value = "模板")
        private String template;

        private Long modelComponentId;

        @ApiModelProperty(value = "参数")
        private Map<String,String> params;

        @ApiModelProperty(value = "内链组件名称")
        private List<String> internalLinkComponentName;

        @ApiModelProperty(value = "文件名称(主要用于处理生成模型库时未被平台引用的组件)")
        private String fileName;
    }
}
