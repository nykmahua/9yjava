package com.vire.code.scenario.module.entity.form.para;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.google.common.collect.Lists;
import com.vire.code.utils.BaseUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 模型实列化参数
 *
 * @author vire
 * @date 2021/10/9 10:50
 */
@ApiModel("模型实列化参数")
public class ParaModuleParametersForm implements Serializable {


    /**
     * 实列化模型paraModuleId
     */
    @ApiModelProperty(value = "Parameters数据库所属的paraModuleId")
    private Long paraModuleId;

    @ApiModelProperty(value = "Parameters展示在前端时所呈现在哪个组件下的的paraModuleId", notes = "组件刚挂载时,两个paraModuleId和parentParaModuleId不同;当挂载后修改了参数时,两个paraModuleId和parentParaModuleId相同")
    private Long parentParaModuleId;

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
    private Long id;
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

    @ApiModelProperty("参数子集")
    private List<ParaModuleParametersForm> children;


    @ApiModelProperty("层级关系")
    private String paramLevel;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdTime;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedTime;

    private String createdBy;


    private String updatedBy;

    public ParaModuleParametersForm add(ParaModuleParametersForm child) {
        if (BaseUtils.isEmpty(child)) {
            this.children = Lists.newArrayList();
        }
        this.children.add(child);
        return this;
    }

    public Long getParaModuleId() {
        return paraModuleId;
    }

    public ParaModuleParametersForm setParaModuleId(Long paraModuleId) {
        this.paraModuleId = paraModuleId;
        return this;
    }

    public List<ParaModuleParametersForm> getChildren() {
        return children;
    }

    public ParaModuleParametersForm setChildren(List<ParaModuleParametersForm> children) {
        this.children = children;
        return this;
    }

    public String getParamLevel() {
        return paramLevel;
    }

    public ParaModuleParametersForm setParamLevel(String paramLevel) {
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

    public ParaModuleParametersForm setClassify(String classify) {
        this.classify = classify;
        return this;
    }

    public Long getId() {
        return id;
    }

    public ParaModuleParametersForm setId(Long id) {
        this.id = id;
        return this;
    }

    public Long getParentParaModuleId() {
        return parentParaModuleId;
    }

    public ParaModuleParametersForm setParentParaModuleId(Long parentParaModuleId) {
        this.parentParaModuleId = parentParaModuleId;
        return this;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public ParaModuleParametersForm setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
        return this;
    }

    public LocalDateTime getUpdatedTime() {
        return updatedTime;
    }

    public ParaModuleParametersForm setUpdatedTime(LocalDateTime updatedTime) {
        this.updatedTime = updatedTime;
        return this;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public ParaModuleParametersForm setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
        return this;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public ParaModuleParametersForm setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
        return this;
    }
}
