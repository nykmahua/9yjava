package com.vire.code.scenario.module.entity.form.para;

import java.io.Serializable;

import io.swagger.annotations.ApiModel;

/**
 * <p>
 * 插入表单对象
 * </p>
 *
 * @author vire
 * @since 2024-03-20 13:46:01
 */
@ApiModel(value = "ParaModuleParametersAddForm", description = "插入表单")
public class ParaModuleParametersAddForm implements Serializable {

    private static final long serialVersionUID = 1L;


    private Long paraModuleId;

    private String name;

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


    public Long getParaModuleId() {
        return paraModuleId;
    }

    public ParaModuleParametersAddForm setParaModuleId(Long paraModuleId) {
        this.paraModuleId = paraModuleId;
        return this;
    }

    public String getName() {
        return name;
    }

    public ParaModuleParametersAddForm setName(String name) {
        this.name = name;
        return this;
    }

    public String getLabel() {
        return label;
    }

    public ParaModuleParametersAddForm setLabel(String label) {
        this.label = label;
        return this;
    }

    public String getValueType() {
        return valueType;
    }

    public ParaModuleParametersAddForm setValueType(String valueType) {
        this.valueType = valueType;
        return this;
    }

    public String getUnit() {
        return unit;
    }

    public ParaModuleParametersAddForm setUnit(String unit) {
        this.unit = unit;
        return this;
    }

    public String getValue() {
        return value;
    }

    public ParaModuleParametersAddForm setValue(String value) {
        this.value = value;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public ParaModuleParametersAddForm setDescription(String description) {
        this.description = description;
        return this;
    }

    public String getEffect() {
        return effect;
    }

    public ParaModuleParametersAddForm setEffect(String effect) {
        this.effect = effect;
        return this;
    }

    public String getSteerable() {
        return steerable;
    }

    public ParaModuleParametersAddForm setSteerable(String steerable) {
        this.steerable = steerable;
        return this;
    }

    public String getClassify() {
        return classify;
    }

    public ParaModuleParametersAddForm setClassify(String classify) {
        this.classify = classify;
        return this;
    }

    public String getValueXml() {
        return valueXml;
    }

    public ParaModuleParametersAddForm setValueXml(String valueXml) {
        this.valueXml = valueXml;
        return this;
    }

    public String getValueJson() {
        return valueJson;
    }

    public ParaModuleParametersAddForm setValueJson(String valueJson) {
        this.valueJson = valueJson;
        return this;
    }

    public String getValueFile() {
        return valueFile;
    }

    public ParaModuleParametersAddForm setValueFile(String valueFile) {
        this.valueFile = valueFile;
        return this;
    }

    public String getUnitType() {
        return unitType;
    }

    public ParaModuleParametersAddForm setUnitType(String unitType) {
        this.unitType = unitType;
        return this;
    }

    public String getParamAuthLevel() {
        return paramAuthLevel;
    }

    public ParaModuleParametersAddForm setParamAuthLevel(String paramAuthLevel) {
        this.paramAuthLevel = paramAuthLevel;
        return this;
    }

    public String gettType() {
        return tType;
    }

    public ParaModuleParametersAddForm settType(String tType) {
        this.tType = tType;
        return this;
    }

    public String getParamLevel() {
        return paramLevel;
    }

    public ParaModuleParametersAddForm setParamLevel(String paramLevel) {
        this.paramLevel = paramLevel;
        return this;
    }

    public String getValueUpper() {
        return valueUpper;
    }

    public ParaModuleParametersAddForm setValueUpper(String valueUpper) {
        this.valueUpper = valueUpper;
        return this;
    }

    public String getValueLower() {
        return valueLower;
    }

    public ParaModuleParametersAddForm setValueLower(String valueLower) {
        this.valueLower = valueLower;
        return this;
    }

    public String getInputType() {
        return inputType;
    }

    public ParaModuleParametersAddForm setInputType(String inputType) {
        this.inputType = inputType;
        return this;
    }

    public String getJsonValue() {
        return jsonValue;
    }

    public ParaModuleParametersAddForm setJsonValue(String jsonValue) {
        this.jsonValue = jsonValue;
        return this;
    }

    public String getIsVisible() {
        return isVisible;
    }

    public ParaModuleParametersAddForm setIsVisible(String isVisible) {
        this.isVisible = isVisible;
        return this;
    }

    @Override
    public String toString() {
        return "ParaModuleParameters{" +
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
