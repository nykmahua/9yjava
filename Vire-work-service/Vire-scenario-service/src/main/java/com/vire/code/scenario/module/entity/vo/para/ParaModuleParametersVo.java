package com.vire.code.scenario.module.entity.vo.para;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.google.common.collect.Lists;
import com.vire.code.utils.BaseUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 模型具体参数信息
 *
 * @author vire
 * @date 2021/10/9 15:44
 */
@ApiModel("模型具体参数信息")
public class ParaModuleParametersVo {
    /**
     * 主键
     */
    @ApiModelProperty("主键")
    private Long id;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("更新时间")
    private LocalDateTime updatedTime;

    /**
     * 创建人员
     */
    @ApiModelProperty("创建人员")
    private String createdBy;

    /**
     * 更新人员
     */
    @ApiModelProperty("更新人员")
    private String updatedBy;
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
    @ApiModelProperty("类型，")
    private String type;

    @ApiModelProperty("参数数值类型，如：double，string 等")
    private String valueType;

    @ApiModelProperty("inputType类型，如：double，string 等")
    private String inputType;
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
    @ApiModelProperty("参数作用范围，true:作用于引擎，false：作用于java")
    private String effect;

    /**
     * 参数是否运行动态修改：true运行修改，false不允许修改
     */
    @ApiModelProperty("参数是否运行动态修改：true运行修改，false不允许修改")
    private String steerable;

    /**
     * 参数归类名称
     */
    @ApiModelProperty("参数归类名称")
    private String classify;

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
     * 平台文件信息
     */
    @ApiModelProperty("文件值")
    private String valueFile;

    @ApiModelProperty("是否可见")
    private String isVisible;
    @ApiModelProperty("参数子集")
    private List<ParaModuleParametersVo> children;


    @ApiModelProperty("层级关系")
    private String paramLevel;

    public ParaModuleParametersVo add(ParaModuleParametersVo child) {
        if (BaseUtils.isEmpty(child)) {
            this.children = Lists.newArrayList();
        }
        this.children.add(child);
        return this;
    }

    public Long getParaModuleId() {
        return paraModuleId;
    }

    public ParaModuleParametersVo setParaModuleId(Long paraModuleId) {
        this.paraModuleId = paraModuleId;
        return this;
    }

    public List<ParaModuleParametersVo> getChildren() {
        return children;
    }

    public ParaModuleParametersVo setChildren(List<ParaModuleParametersVo> children) {
        this.children = children;
        return this;
    }

    public String getParamLevel() {
        return paramLevel;
    }

    public ParaModuleParametersVo setParamLevel(String paramLevel) {
        this.paramLevel = paramLevel;
        return this;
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

    public String getEffect() {
        return effect;
    }

    public void setEffect(String effect) {
        this.effect = effect;
    }

    public String getSteerable() {
        return steerable;
    }

    public void setSteerable(String steerable) {
        this.steerable = steerable;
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

    public String getValueFile() {
        return valueFile;
    }

    public void setValueFile(String valueFile) {
        this.valueFile = valueFile;
    }

    public String getClassify() {
        return classify;
    }

    public ParaModuleParametersVo setClassify(String classify) {
        this.classify = classify;
        return this;
    }

    public Long getId() {
        return id;
    }

    public ParaModuleParametersVo setId(Long id) {
        this.id = id;
        return this;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public ParaModuleParametersVo setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
        return this;
    }

    public LocalDateTime getUpdatedTime() {
        return updatedTime;
    }

    public ParaModuleParametersVo setUpdatedTime(LocalDateTime updatedTime) {
        this.updatedTime = updatedTime;
        return this;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public ParaModuleParametersVo setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
        return this;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public ParaModuleParametersVo setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
        return this;
    }

    public String getValueType() {
        return valueType;
    }

    public void setValueType(String valueType) {
        this.valueType = valueType;
    }

    public String getInputType() {
        return inputType;
    }

    public void setInputType(String inputType) {
        this.inputType = inputType;
    }

    public String getIsVisible() {
        return isVisible;
    }

    public void setIsVisible(String isVisible) {
        this.isVisible = isVisible;
    }
}
