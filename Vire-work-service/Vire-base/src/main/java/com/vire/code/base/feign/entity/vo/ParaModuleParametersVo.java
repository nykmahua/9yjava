package com.vire.code.base.feign.entity.vo;

import com.vire.code.entity.vo.BaseVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 模型具体参数信息
 *
 * @author vire
 * @date 2021/10/9 15:44
 */
@ApiModel("模型具体参数信息")
public class ParaModuleParametersVo extends BaseVo {

    /**
     * 实列化模型paraModuleId
     */
    @ApiModelProperty("实列化模型paraModuleId")
    private Long paraModuleId;

    /**
     * 参数字段名称
     */
    @ApiModelProperty("参数字段名称")
    private String name;

    /**
     * 参数中文名称
     */
    @ApiModelProperty("参数中文名称")
    private String label;

    /**
     * 参数数值类型，如：double，string 等
     */
    @ApiModelProperty("参数数值类型，如：double，string 等")
    private String type;

    /**
     * 参数单位，如：bit
     */
    @ApiModelProperty("参数单位，如：bit")
    private String unit;

    /**
     * 参数值
     */
    @ApiModelProperty("参数值")
    private String value;

    /**
     * 描述信息
     */
    @ApiModelProperty("描述信息")
    private String description;

    /**
     * 参数作用范围，true:作用于引擎，false：作用于java
     */
    @ApiModelProperty("effect")
    private String effect;

    /**
     * xml 原始内容
     */
    @ApiModelProperty("xml 原始内容")
    private String valueXml;

    /**
     * xml 转换后的json数据
     */
    @ApiModelProperty("xml 转换后的json数据")
    private String valueJson;

    /**
     * 文件值
     */
    @ApiModelProperty("文件值")
    private String valueFile;

    public Long getParaModuleId() {
        return paraModuleId;
    }

    public void setParaModuleId(Long paraModuleId) {
        this.paraModuleId = paraModuleId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getValueXml() {
        return valueXml;
    }

    public void setValueXml(String valueXml) {
        this.valueXml = valueXml;
    }

    public String getValueJson() {
        return valueJson;
    }

    public void setValueJson(String valueJson) {
        this.valueJson = valueJson;
    }

    public String getEffect() {
        return effect;
    }

    public void setEffect(String effect) {
        this.effect = effect;
    }

    public String getValueFile() {
        return valueFile;
    }

    public void setValueFile(String valueFile) {
        this.valueFile = valueFile;
    }
}
