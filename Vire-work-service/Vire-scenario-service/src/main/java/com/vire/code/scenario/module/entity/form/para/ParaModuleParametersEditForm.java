package com.vire.code.scenario.module.entity.form.para;

import java.io.Serializable;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotNull;

/**
 * <p>
 * 编辑表单对象
 * </p>
 *
 * @author vire
 * @since 2024-03-20 13:46:01
 */
@ApiModel(value = "编辑表单对象", description = "编辑表单")
public class ParaModuleParametersEditForm implements Serializable {

    private static final long serialVersionUID = 1L;
    @NotNull(message = "id不能为空")
    @ApiModelProperty(value = "id")
    private Long id;

    @NotNull(message = "模型id不能为空")
    @ApiModelProperty(value = "模型id")
    private Long paraModuleId;
    @ApiModelProperty(value = "名称")
    private String name;
    @ApiModelProperty(value = "label")
    private String label;

    private String valueType;

    private String unit;

    private String value;

    private String description;

    private String effect;

    private String steerable;

    private String classify;

    private String valueXml;

    private String valueJson;

    private String valueFile;

    private String unitType;

    private String paramAuthLevel;

    private String tType;

    private String paramLevel;

    private String valueUpper;

    private String valueLower;

    private String inputType;

    private String jsonValue;

    private String isVisible;

    public Long getId() {
        return id;
    }

    public ParaModuleParametersEditForm setId(Long id) {
        this.id = id;
        return this;
    }

    public Long getParaModuleId() {
        return paraModuleId;
    }

    public ParaModuleParametersEditForm setParaModuleId(Long paraModuleId) {
        this.paraModuleId = paraModuleId;
        return this;
    }

    public String getName() {
        return name;
    }

    public ParaModuleParametersEditForm setName(String name) {
        this.name = name;
        return this;
    }

    public String getLabel() {
        return label;
    }

    public ParaModuleParametersEditForm setLabel(String label) {
        this.label = label;
        return this;
    }

    public String getValueType() {
        return valueType;
    }

    public ParaModuleParametersEditForm setValueType(String valueType) {
        this.valueType = valueType;
        return this;
    }

    public String getUnit() {
        return unit;
    }

    public ParaModuleParametersEditForm setUnit(String unit) {
        this.unit = unit;
        return this;
    }

    public String getValue() {
        return value;
    }

    public ParaModuleParametersEditForm setValue(String value) {
        this.value = value;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public ParaModuleParametersEditForm setDescription(String description) {
        this.description = description;
        return this;
    }

    public String getEffect() {
        return effect;
    }

    public ParaModuleParametersEditForm setEffect(String effect) {
        this.effect = effect;
        return this;
    }

    public String getSteerable() {
        return steerable;
    }

    public ParaModuleParametersEditForm setSteerable(String steerable) {
        this.steerable = steerable;
        return this;
    }

    public String getClassify() {
        return classify;
    }

    public ParaModuleParametersEditForm setClassify(String classify) {
        this.classify = classify;
        return this;
    }

    public String getValueXml() {
        return valueXml;
    }

    public ParaModuleParametersEditForm setValueXml(String valueXml) {
        this.valueXml = valueXml;
        return this;
    }

    public String getValueJson() {
        return valueJson;
    }

    public ParaModuleParametersEditForm setValueJson(String valueJson) {
        this.valueJson = valueJson;
        return this;
    }

    public String getValueFile() {
        return valueFile;
    }

    public ParaModuleParametersEditForm setValueFile(String valueFile) {
        this.valueFile = valueFile;
        return this;
    }

    public String getUnitType() {
        return unitType;
    }

    public ParaModuleParametersEditForm setUnitType(String unitType) {
        this.unitType = unitType;
        return this;
    }

    public String getParamAuthLevel() {
        return paramAuthLevel;
    }

    public ParaModuleParametersEditForm setParamAuthLevel(String paramAuthLevel) {
        this.paramAuthLevel = paramAuthLevel;
        return this;
    }

    public String gettType() {
        return tType;
    }

    public ParaModuleParametersEditForm settType(String tType) {
        this.tType = tType;
        return this;
    }

    public String getParamLevel() {
        return paramLevel;
    }

    public ParaModuleParametersEditForm setParamLevel(String paramLevel) {
        this.paramLevel = paramLevel;
        return this;
    }

    public String getValueUpper() {
        return valueUpper;
    }

    public ParaModuleParametersEditForm setValueUpper(String valueUpper) {
        this.valueUpper = valueUpper;
        return this;
    }

    public String getValueLower() {
        return valueLower;
    }

    public ParaModuleParametersEditForm setValueLower(String valueLower) {
        this.valueLower = valueLower;
        return this;
    }

    public String getInputType() {
        return inputType;
    }

    public ParaModuleParametersEditForm setInputType(String inputType) {
        this.inputType = inputType;
        return this;
    }

    public String getJsonValue() {
        return jsonValue;
    }

    public ParaModuleParametersEditForm setJsonValue(String jsonValue) {
        this.jsonValue = jsonValue;
        return this;
    }

    public String getIsVisible() {
        return isVisible;
    }

    public ParaModuleParametersEditForm setIsVisible(String isVisible) {
        this.isVisible = isVisible;
        return this;
    }

    @Override
    public String toString() {
        return "ParaModuleParameters{" +
                "id = " + id +
                ", paraModuleId = " + paraModuleId +
                ", name = " + name +
                ", label = " + label +
                ", valueType = " + valueType +
                ", unit = " + unit +
                ", value = " + value +
                ", description = " + description +
                ", effect = " + effect +
                ", steerable = " + steerable +
                ", classify = " + classify +
                ", valueXml = " + valueXml +
                ", valueJson = " + valueJson +
                ", valueFile = " + valueFile +
                ", unitType = " + unitType +
                ", paramAuthLevel = " + paramAuthLevel +
                ", tType = " + tType +
                ", paramLevel = " + paramLevel +
                ", valueUpper = " + valueUpper +
                ", valueLower = " + valueLower +
                ", inputType = " + inputType +
                ", jsonValue = " + jsonValue +
                ", isVisible = " + isVisible +
                "}";
    }
}
