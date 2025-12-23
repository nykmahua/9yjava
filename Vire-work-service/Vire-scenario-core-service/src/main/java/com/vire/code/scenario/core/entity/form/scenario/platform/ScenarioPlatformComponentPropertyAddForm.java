package com.vire.code.scenario.core.entity.form.scenario.platform;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ScenarioPlatformComponentPropertyAddForm {

    /**
     * 组件类型
     */
    @ApiModelProperty("组件类型")
    private String componentType;

    /**
     * 属性名称
     */
    @ApiModelProperty("属性名称")
    private String propertyName;

    /**
     * 显示字段
     */
    @ApiModelProperty(value = "显示字段")
    private String label;

    /**
     * 显示类型
     */
    @ApiModelProperty("显示类型")
    private String labelType;

    /**
     * 是否存在单位
     */
    @ApiModelProperty("是否存在单位")
    private String existUnit;

    @ApiModelProperty(value = "单位类型")
    private String unitType;

    /**
     * 单位列表
     */
    @ApiModelProperty("单位列表")
    private String unitList;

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
    private String isVisible;

    /**
     * 脚本代码
     */
    @ApiModelProperty("脚本代码")
    private String command;

    /**
     * 属于
     */
    @ApiModelProperty("属于")
    private String beLongTo;
}
