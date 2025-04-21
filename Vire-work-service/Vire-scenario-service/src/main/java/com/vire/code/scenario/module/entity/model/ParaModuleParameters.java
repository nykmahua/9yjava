package com.vire.code.scenario.module.entity.model;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 实体类
 * </p>
 *
 * @author vire
 * @date 2024-03-20 13:46:01
 */
@TableName("EP_PARA_MODULE_PARAMETERS")
public class ParaModuleParameters implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField("PARA_MODULE_ID")
    private Long paraModuleId;

    @TableField("NAME")
    private String name;

    @TableField("LABEL")
    private String label;

    @TableField("VALUE_TYPE")
    private String valueType;

    @TableField("UNIT")
    private String unit;

    @TableField("VALUE")
    private String value;

    @TableField("DESCRIPTION")
    private String description;

    @TableField("EFFECT")
    private String effect;

    @TableField("STEERABLE")
    private String steerable;

    @TableField("CLASSIFY")
    private String classify;

    @TableField("VALUE_XML")
    private String valueXml;

    @TableField("VALUE_JSON")
    private String valueJson;

    @TableField("VALUE_FILE")
    private String valueFile;

    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    @TableField(value = "UPDATED_TIME", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    @TableField(value = "CREATED_BY", fill = FieldFill.INSERT)
    private String createdBy;

    @TableField(value = "UPDATED_BY", fill = FieldFill.INSERT_UPDATE)
    private String updatedBy;

    @TableField("UNIT_TYPE")
    private String unitType;

    @TableField("PARAM_AUTH_LEVEL")
    private String paramAuthLevel;

    @TableField("T_TYPE")
    private String tType;

    @TableField("\"ParamLevel\"")
    private String paramLevel;

    @TableField("VALUE_UPPER")
    private String valueUpper;

    @TableField("VALUE_LOWER")
    private String valueLower;

    @TableField("INPUT_TYPE")
    private String inputType;

    @TableField("JSON_VALUE")
    private String jsonValue;

    @TableField("IS_VISIBLE")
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

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public ParaModuleParameters setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
        return this;
    }

    public LocalDateTime getUpdatedTime() {
        return updatedTime;
    }

    public ParaModuleParameters setUpdatedTime(LocalDateTime updatedTime) {
        this.updatedTime = updatedTime;
        return this;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public ParaModuleParameters setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
        return this;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public ParaModuleParameters setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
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
                ", createdTime = " + createdTime +
                ", updatedTime = " + updatedTime +
                ", createdBy = " + createdBy +
                ", updatedBy = " + updatedBy +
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
