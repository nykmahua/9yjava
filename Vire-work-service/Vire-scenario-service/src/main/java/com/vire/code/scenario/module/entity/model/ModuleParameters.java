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
 * @date 2024-03-20 13:46:00
 */
@TableName("EP_MODULE_PARAMETERS")
public class ModuleParameters implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField("MODULE_ID")
    private Long moduleId;

    @TableField("NAME")
    private String name;

    @TableField("LABEL")
    private String label;

    @TableField("VALUE_TYPE")
    private String valueType;

    @TableField("INPUT_TYPE")
    private String inputType;

    @TableField("UNIT")
    private String unit;

    @TableField("MIN")
    private String min;

    @TableField("MAX")
    private String max;

    @TableField("VALUE")
    private String value;

    @TableField("DESCRIPTION")
    private String description;

    @TableField("VISIBLE")
    private Byte visible;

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

    @TableField("ENUM_DESC")
    private String enumDesc;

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

    @TableField("PARAM_GROUP")
    private String paramGroup;

    @TableField("PARAM_AUTH_LEVEL")
    private String paramAuthLevel;

    @TableField("T_TYPE")
    private String tType;

    @TableField("\"ParamLevel\"")
    private String paramLevel;

    @TableField("JSON_VALUE")
    private byte[] jsonValue;

    @TableField("IS_VISIBLE")
    private String isVisible;

    public Long getId() {
        return id;
    }

    public ModuleParameters setId(Long id) {
        this.id = id;
        return this;
    }

    public Long getModuleId() {
        return moduleId;
    }

    public ModuleParameters setModuleId(Long moduleId) {
        this.moduleId = moduleId;
        return this;
    }

    public String getName() {
        return name;
    }

    public ModuleParameters setName(String name) {
        this.name = name;
        return this;
    }

    public String getLabel() {
        return label;
    }

    public ModuleParameters setLabel(String label) {
        this.label = label;
        return this;
    }

    public String getValueType() {
        return valueType;
    }

    public ModuleParameters setValueType(String valueType) {
        this.valueType = valueType;
        return this;
    }

    public String getInputType() {
        return inputType;
    }

    public ModuleParameters setInputType(String inputType) {
        this.inputType = inputType;
        return this;
    }

    public String getUnit() {
        return unit;
    }

    public ModuleParameters setUnit(String unit) {
        this.unit = unit;
        return this;
    }

    public String getMin() {
        return min;
    }

    public ModuleParameters setMin(String min) {
        this.min = min;
        return this;
    }

    public String getMax() {
        return max;
    }

    public ModuleParameters setMax(String max) {
        this.max = max;
        return this;
    }

    public String getValue() {
        return value;
    }

    public ModuleParameters setValue(String value) {
        this.value = value;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public ModuleParameters setDescription(String description) {
        this.description = description;
        return this;
    }

    public Byte getVisible() {
        return visible;
    }

    public ModuleParameters setVisible(Byte visible) {
        this.visible = visible;
        return this;
    }

    public String getEffect() {
        return effect;
    }

    public ModuleParameters setEffect(String effect) {
        this.effect = effect;
        return this;
    }

    public String getSteerable() {
        return steerable;
    }

    public ModuleParameters setSteerable(String steerable) {
        this.steerable = steerable;
        return this;
    }

    public String getClassify() {
        return classify;
    }

    public ModuleParameters setClassify(String classify) {
        this.classify = classify;
        return this;
    }

    public String getValueXml() {
        return valueXml;
    }

    public ModuleParameters setValueXml(String valueXml) {
        this.valueXml = valueXml;
        return this;
    }

    public String getValueJson() {
        return valueJson;
    }

    public ModuleParameters setValueJson(String valueJson) {
        this.valueJson = valueJson;
        return this;
    }

    public String getValueFile() {
        return valueFile;
    }

    public ModuleParameters setValueFile(String valueFile) {
        this.valueFile = valueFile;
        return this;
    }

    public String getEnumDesc() {
        return enumDesc;
    }

    public ModuleParameters setEnumDesc(String enumDesc) {
        this.enumDesc = enumDesc;
        return this;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public ModuleParameters setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
        return this;
    }

    public LocalDateTime getUpdatedTime() {
        return updatedTime;
    }

    public ModuleParameters setUpdatedTime(LocalDateTime updatedTime) {
        this.updatedTime = updatedTime;
        return this;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public ModuleParameters setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
        return this;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public ModuleParameters setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
        return this;
    }

    public String getUnitType() {
        return unitType;
    }

    public ModuleParameters setUnitType(String unitType) {
        this.unitType = unitType;
        return this;
    }

    public String getParamGroup() {
        return paramGroup;
    }

    public ModuleParameters setParamGroup(String paramGroup) {
        this.paramGroup = paramGroup;
        return this;
    }

    public String getParamAuthLevel() {
        return paramAuthLevel;
    }

    public ModuleParameters setParamAuthLevel(String paramAuthLevel) {
        this.paramAuthLevel = paramAuthLevel;
        return this;
    }

    public String gettType() {
        return tType;
    }

    public ModuleParameters settType(String tType) {
        this.tType = tType;
        return this;
    }

    public String getParamLevel() {
        return paramLevel;
    }

    public ModuleParameters setParamLevel(String paramLevel) {
        this.paramLevel = paramLevel;
        return this;
    }

    public byte[] getJsonValue() {
        return jsonValue;
    }

    public ModuleParameters setJsonValue(byte[] jsonValue) {
        this.jsonValue = jsonValue;
        return this;
    }

    public String getIsVisible() {
        return isVisible;
    }

    public ModuleParameters setIsVisible(String isVisible) {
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
                ", createdTime = " + createdTime +
                ", updatedTime = " + updatedTime +
                ", createdBy = " + createdBy +
                ", updatedBy = " + updatedBy +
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
