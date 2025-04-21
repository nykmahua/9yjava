package com.vire.code.scenario.module.entity.form.origin;

import java.io.Serializable;

import io.swagger.annotations.ApiModel;

/**
 * <p>
 * 插入表单对象
 * </p>
 *
 * @author vire
 * @since 2024-03-20 13:46:00
 */
@ApiModel(value = "插入表单对象", description = "插入表单")
public class ModuleParametersAddForm implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long moduleId;

    private String name;

    private String label;

    private String valueType;

    private String inputType;

    private String unit;

    private String min;

    private String max;

    private String value;

    private String description;

    private Byte visible;

    private String effect;

    private String steerable;

    private String classify;

    private String valueXml;

    private String valueJson;

    private String valueFile;

    private String enumDesc;

    private String unitType;

    private String paramGroup;

    private String paramAuthLevel;

    private String tType;

    private String paramLevel;

    private byte[] jsonValue;

    private String isVisible;

    public Long getId() {
        return id;
    }

    public ModuleParametersAddForm setId(Long id) {
        this.id = id;
        return this;
    }

    public Long getModuleId() {
        return moduleId;
    }

    public ModuleParametersAddForm setModuleId(Long moduleId) {
        this.moduleId = moduleId;
        return this;
    }

    public String getName() {
        return name;
    }

    public ModuleParametersAddForm setName(String name) {
        this.name = name;
        return this;
    }

    public String getLabel() {
        return label;
    }

    public ModuleParametersAddForm setLabel(String label) {
        this.label = label;
        return this;
    }

    public String getValueType() {
        return valueType;
    }

    public ModuleParametersAddForm setValueType(String valueType) {
        this.valueType = valueType;
        return this;
    }

    public String getInputType() {
        return inputType;
    }

    public ModuleParametersAddForm setInputType(String inputType) {
        this.inputType = inputType;
        return this;
    }

    public String getUnit() {
        return unit;
    }

    public ModuleParametersAddForm setUnit(String unit) {
        this.unit = unit;
        return this;
    }

    public String getMin() {
        return min;
    }

    public ModuleParametersAddForm setMin(String min) {
        this.min = min;
        return this;
    }

    public String getMax() {
        return max;
    }

    public ModuleParametersAddForm setMax(String max) {
        this.max = max;
        return this;
    }

    public String getValue() {
        return value;
    }

    public ModuleParametersAddForm setValue(String value) {
        this.value = value;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public ModuleParametersAddForm setDescription(String description) {
        this.description = description;
        return this;
    }

    public Byte getVisible() {
        return visible;
    }

    public ModuleParametersAddForm setVisible(Byte visible) {
        this.visible = visible;
        return this;
    }

    public String getEffect() {
        return effect;
    }

    public ModuleParametersAddForm setEffect(String effect) {
        this.effect = effect;
        return this;
    }

    public String getSteerable() {
        return steerable;
    }

    public ModuleParametersAddForm setSteerable(String steerable) {
        this.steerable = steerable;
        return this;
    }

    public String getClassify() {
        return classify;
    }

    public ModuleParametersAddForm setClassify(String classify) {
        this.classify = classify;
        return this;
    }

    public String getValueXml() {
        return valueXml;
    }

    public ModuleParametersAddForm setValueXml(String valueXml) {
        this.valueXml = valueXml;
        return this;
    }

    public String getValueJson() {
        return valueJson;
    }

    public ModuleParametersAddForm setValueJson(String valueJson) {
        this.valueJson = valueJson;
        return this;
    }

    public String getValueFile() {
        return valueFile;
    }

    public ModuleParametersAddForm setValueFile(String valueFile) {
        this.valueFile = valueFile;
        return this;
    }

    public String getEnumDesc() {
        return enumDesc;
    }

    public ModuleParametersAddForm setEnumDesc(String enumDesc) {
        this.enumDesc = enumDesc;
        return this;
    }

    public String getUnitType() {
        return unitType;
    }

    public ModuleParametersAddForm setUnitType(String unitType) {
        this.unitType = unitType;
        return this;
    }

    public String getParamGroup() {
        return paramGroup;
    }

    public ModuleParametersAddForm setParamGroup(String paramGroup) {
        this.paramGroup = paramGroup;
        return this;
    }

    public String getParamAuthLevel() {
        return paramAuthLevel;
    }

    public ModuleParametersAddForm setParamAuthLevel(String paramAuthLevel) {
        this.paramAuthLevel = paramAuthLevel;
        return this;
    }

    public String gettType() {
        return tType;
    }

    public ModuleParametersAddForm settType(String tType) {
        this.tType = tType;
        return this;
    }

    public String getParamLevel() {
        return paramLevel;
    }

    public ModuleParametersAddForm setParamLevel(String paramLevel) {
        this.paramLevel = paramLevel;
        return this;
    }

    public byte[] getJsonValue() {
        return jsonValue;
    }

    public ModuleParametersAddForm setJsonValue(byte[] jsonValue) {
        this.jsonValue = jsonValue;
        return this;
    }

    public String getIsVisible() {
        return isVisible;
    }

    public ModuleParametersAddForm setIsVisible(String isVisible) {
        this.isVisible = isVisible;
        return this;
    }

    @Override
    public String toString() {
        return "ModuleParameters{" +
                "id = " + id +
                ", moduleId = " + moduleId +
                ", name = " + name +
                ", label = " + label +
                ", valueType = " + valueType +
                ", inputType = " + inputType +
                ", unit = " + unit +
                ", min = " + min +
                ", max = " + max +
                ", value = " + value +
                ", description = " + description +
                ", visible = " + visible +
                ", effect = " + effect +
                ", steerable = " + steerable +
                ", classify = " + classify +
                ", valueXml = " + valueXml +
                ", valueJson = " + valueJson +
                ", valueFile = " + valueFile +
                ", enumDesc = " + enumDesc +
                ", unitType = " + unitType +
                ", paramGroup = " + paramGroup +
                ", paramAuthLevel = " + paramAuthLevel +
                ", tType = " + tType +
                ", paramLevel = " + paramLevel +
                ", jsonValue = " + jsonValue +
                ", isVisible = " + isVisible +
                "}";
    }
}
