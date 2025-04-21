package com.vire.code.scenario.scenario.entity.vo;

import java.util.List;

import com.google.common.collect.Lists;
import com.vire.code.utils.BaseUtils;
import io.swagger.annotations.ApiModel;
import com.vire.code.entity.vo.BaseQueryVo;

/**
 * <p>
 *  VO 实体类
 * </p>
 *
 * @author vire
 * @since 2024-05-14 21:05:53
 */
@ApiModel(value = "ModuleParametersVo", description = "")
public class ModuleParametersVo extends BaseQueryVo {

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

    private List<ModuleParametersVo> children;

    public List<ModuleParametersVo> getChildren() {
        return children;
    }

    public void setChildren(List<ModuleParametersVo> children) {
        this.children = children;
    }

    public ModuleParametersVo add(ModuleParametersVo child) {
        if (BaseUtils.isEmpty(child)) {
            this.children = Lists.newArrayList();
        }
        this.children.add(child);
        return this;
    }
    public Long getId() {
        return id;
    }

    public ModuleParametersVo setId(Long id) {
        this.id = id;
        return this;
    }

    public Long getParaModuleId() {
        return paraModuleId;
    }

    public ModuleParametersVo setParaModuleId(Long paraModuleId) {
        this.paraModuleId = paraModuleId;
        return this;
    }

    public String getName() {
        return name;
    }

    public ModuleParametersVo setName(String name) {
        this.name = name;
        return this;
    }

    public String getLabel() {
        return label;
    }

    public ModuleParametersVo setLabel(String label) {
        this.label = label;
        return this;
    }

    public String getValueType() {
        return valueType;
    }

    public ModuleParametersVo setValueType(String valueType) {
        this.valueType = valueType;
        return this;
    }

    public String getUnit() {
        return unit;
    }

    public ModuleParametersVo setUnit(String unit) {
        this.unit = unit;
        return this;
    }

    public String getValue() {
        return value;
    }

    public ModuleParametersVo setValue(String value) {
        this.value = value;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public ModuleParametersVo setDescription(String description) {
        this.description = description;
        return this;
    }

    public String getEffect() {
        return effect;
    }

    public ModuleParametersVo setEffect(String effect) {
        this.effect = effect;
        return this;
    }

    public String getSteerable() {
        return steerable;
    }

    public ModuleParametersVo setSteerable(String steerable) {
        this.steerable = steerable;
        return this;
    }

    public String getClassify() {
        return classify;
    }

    public ModuleParametersVo setClassify(String classify) {
        this.classify = classify;
        return this;
    }

    public String getValueXml() {
        return valueXml;
    }

    public ModuleParametersVo setValueXml(String valueXml) {
        this.valueXml = valueXml;
        return this;
    }

    public String getValueJson() {
        return valueJson;
    }

    public ModuleParametersVo setValueJson(String valueJson) {
        this.valueJson = valueJson;
        return this;
    }

    public String getValueFile() {
        return valueFile;
    }

    public ModuleParametersVo setValueFile(String valueFile) {
        this.valueFile = valueFile;
        return this;
    }

    public String getUnitType() {
        return unitType;
    }

    public ModuleParametersVo setUnitType(String unitType) {
        this.unitType = unitType;
        return this;
    }

    public String getParamAuthLevel() {
        return paramAuthLevel;
    }

    public ModuleParametersVo setParamAuthLevel(String paramAuthLevel) {
        this.paramAuthLevel = paramAuthLevel;
        return this;
    }

    public String gettType() {
        return tType;
    }

    public ModuleParametersVo settType(String tType) {
        this.tType = tType;
        return this;
    }

    public String getParamLevel() {
        return paramLevel;
    }

    public ModuleParametersVo setParamLevel(String paramLevel) {
        this.paramLevel = paramLevel;
        return this;
    }

    public String getValueUpper() {
        return valueUpper;
    }

    public ModuleParametersVo setValueUpper(String valueUpper) {
        this.valueUpper = valueUpper;
        return this;
    }

    public String getValueLower() {
        return valueLower;
    }

    public ModuleParametersVo setValueLower(String valueLower) {
        this.valueLower = valueLower;
        return this;
    }

    public String getInputType() {
        return inputType;
    }

    public ModuleParametersVo setInputType(String inputType) {
        this.inputType = inputType;
        return this;
    }


    public String getJsonValue() {
        return jsonValue;
    }

    public void setJsonValue(String jsonValue) {
        this.jsonValue = jsonValue;
    }

    public String getIsVisible() {
        return isVisible;
    }

    public ModuleParametersVo setIsVisible(String isVisible) {
        this.isVisible = isVisible;
        return this;
    }

    @Override
    public String toString() {
        return "ModuleParameters{" +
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
