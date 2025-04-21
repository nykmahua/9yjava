package com.vire.code.base.feign.entity.model;


import java.io.Serializable;

/**
 * <p>
 * 实体类
 * </p>
 *
 * @author vire
 * @date 2024-03-20 13:46:01
 */
public class ParaModuleParameters implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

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

    public Long getId() {
        return id;
    }

    public ParaModuleParameters setId(Long id) {
        this.id = id;
        return this;
    }

    public Long getParaModuleId() {
        return paraModuleId;
    }

    public ParaModuleParameters setParaModuleId(Long paraModuleId) {
        this.paraModuleId = paraModuleId;
        return this;
    }

    public String getName() {
        return name;
    }

    public ParaModuleParameters setName(String name) {
        this.name = name;
        return this;
    }

    public String getLabel() {
        return label;
    }

    public ParaModuleParameters setLabel(String label) {
        this.label = label;
        return this;
    }

    public String getValueType() {
        return valueType;
    }

    public ParaModuleParameters setValueType(String valueType) {
        this.valueType = valueType;
        return this;
    }

    public String getUnit() {
        return unit;
    }

    public ParaModuleParameters setUnit(String unit) {
        this.unit = unit;
        return this;
    }

    public String getValue() {
        return value;
    }

    public ParaModuleParameters setValue(String value) {
        this.value = value;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public ParaModuleParameters setDescription(String description) {
        this.description = description;
        return this;
    }

    public String getEffect() {
        return effect;
    }

    public ParaModuleParameters setEffect(String effect) {
        this.effect = effect;
        return this;
    }

    public String getSteerable() {
        return steerable;
    }

    public ParaModuleParameters setSteerable(String steerable) {
        this.steerable = steerable;
        return this;
    }

    public String getClassify() {
        return classify;
    }

    public ParaModuleParameters setClassify(String classify) {
        this.classify = classify;
        return this;
    }

    public String getValueXml() {
        return valueXml;
    }

    public ParaModuleParameters setValueXml(String valueXml) {
        this.valueXml = valueXml;
        return this;
    }

    public String getValueJson() {
        return valueJson;
    }

    public ParaModuleParameters setValueJson(String valueJson) {
        this.valueJson = valueJson;
        return this;
    }

    public String getValueFile() {
        return valueFile;
    }

    public ParaModuleParameters setValueFile(String valueFile) {
        this.valueFile = valueFile;
        return this;
    }

    public String getUnitType() {
        return unitType;
    }

    public ParaModuleParameters setUnitType(String unitType) {
        this.unitType = unitType;
        return this;
    }

    public String getParamAuthLevel() {
        return paramAuthLevel;
    }

    public ParaModuleParameters setParamAuthLevel(String paramAuthLevel) {
        this.paramAuthLevel = paramAuthLevel;
        return this;
    }

    public String gettType() {
        return tType;
    }

    public ParaModuleParameters settType(String tType) {
        this.tType = tType;
        return this;
    }

    public String getParamLevel() {
        return paramLevel;
    }

    public ParaModuleParameters setParamLevel(String paramLevel) {
        this.paramLevel = paramLevel;
        return this;
    }

    public String getValueUpper() {
        return valueUpper;
    }

    public ParaModuleParameters setValueUpper(String valueUpper) {
        this.valueUpper = valueUpper;
        return this;
    }

    public String getValueLower() {
        return valueLower;
    }

    public ParaModuleParameters setValueLower(String valueLower) {
        this.valueLower = valueLower;
        return this;
    }

    public String getInputType() {
        return inputType;
    }

    public ParaModuleParameters setInputType(String inputType) {
        this.inputType = inputType;
        return this;
    }

    public String getJsonValue() {
        return jsonValue;
    }

    public ParaModuleParameters setJsonValue(String jsonValue) {
        this.jsonValue = jsonValue;
        return this;
    }

    public String getIsVisible() {
        return isVisible;
    }

    public ParaModuleParameters setIsVisible(String isVisible) {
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
