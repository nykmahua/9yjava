package com.vire.code.scenario.core.entity.vo.scenario.platform;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ScenarioPlatformComponentPropertyVO {

    @ApiModelProperty(value = "属性ID")
    private Long id;

    @ApiModelProperty(value = "业务ID")
    private Long businessId;

    /**
     * 组件类型
     */
    @ApiModelProperty("组件类型")
    private String componentType;

    /**
     * 属性名称
     */
    @ApiModelProperty("属性名称")
    private String name;

    /**
     * 显示值
     */
    private String label;

    /**
     * 显示类型
     */
    @ApiModelProperty("显示类型")
    private String type;

    /**
     * 是否存在单位
     */
    @ApiModelProperty("是否存在单位")
    private String existUnit;

    /**
     * 单位列表
     */
    @ApiModelProperty("单位列表")
    private String enumOptions;

    /**
     * 属性单位
     */
    @ApiModelProperty("属性单位")
    private String unit;

    /**
     * 默认值
     */
    @ApiModelProperty("默认值")
    private String defaultValue;

    /**
     * 默认单位值
     */
    @ApiModelProperty("默认单位值")
    private String defaultUnit;

    /**
     * 是否显示
     */
    @ApiModelProperty("是否显示")
    private Boolean isVisible;

    /**
     * 脚本代码
     */
    @ApiModelProperty("脚本代码")
    private String command;

    /**
     * 属于
     */
    @ApiModelProperty("属于")
    private String belongTo;

    @ApiModelProperty(value = "值")
    private String value;

    @ApiModelProperty(value = "单位类型")
    private String valueType;
}
