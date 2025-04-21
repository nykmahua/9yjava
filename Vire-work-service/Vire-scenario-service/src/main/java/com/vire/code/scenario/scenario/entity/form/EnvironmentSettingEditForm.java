package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * <p>
 * 环境配置表 编辑表单对象
 * </p>
 *
 * @author vire
 * @since 2024-05-20 15:35:33
 */
@ApiModel(value = "环境配置表编辑表单对象", description = "环境配置表编辑表单")
public class EnvironmentSettingEditForm implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 想定ID
     */
    @ApiModelProperty(value = "想定ID", required = false)
    @NotNull(message = "想定ID不能为空！")
    private Long scenarioId;

    /**
     * 地表覆盖类型
     */
    @ApiModelProperty(value = "地表覆盖类型", required = false)
    private String coverType;

    /**
     * 地形类型
     */
    @ApiModelProperty(value = "地形类型", required = false)
    private String terrainType;

    /**
     * 海况
     */
    @ApiModelProperty(value = "海况", required = false)
    private Integer seaThing;

    /**
     * 风速
     */
    @ApiModelProperty(value = "风速", required = false)
    private String windSpeed;

    /**
     * 风向
     */
    @ApiModelProperty(value = "风向", required = false)
    private String windDirection;

    /**
     * 云层最小范围
     */
    @ApiModelProperty(value = "云层最小范围", required = false)
    private String cloudMinScope;

    /**
     * 云层最大范围
     */
    @ApiModelProperty(value = "云层最大范围", required = false)
    private String cloudMaxScope;

    /**
     * 含水密度
     */
    @ApiModelProperty(value = "含水密度", required = false)
    private String waterDensity;

    /**
     * 降雨高度
     */
    @ApiModelProperty(value = "降雨高度", required = false)
    private String rainfallHeight;

    /**
     * 降雨速度
     */
    @ApiModelProperty(value = "降雨速度", required = false)
    private String rainfallSpeed;


    public Long getScenarioId() {
        return scenarioId;
    }

    public EnvironmentSettingEditForm setScenarioId(Long scenarioId) {
        this.scenarioId = scenarioId;
        return this;
    }

    public String getCoverType() {
        return coverType;
    }

    public EnvironmentSettingEditForm setCoverType(String coverType) {
        this.coverType = coverType;
        return this;
    }

    public String getTerrainType() {
        return terrainType;
    }

    public EnvironmentSettingEditForm setTerrainType(String terrainType) {
        this.terrainType = terrainType;
        return this;
    }

    public Integer getSeaThing() {
        return seaThing;
    }

    public EnvironmentSettingEditForm setSeaThing(Integer seaThing) {
        this.seaThing = seaThing;
        return this;
    }

    public String getWindSpeed() {
        return windSpeed;
    }

    public EnvironmentSettingEditForm setWindSpeed(String windSpeed) {
        this.windSpeed = windSpeed;
        return this;
    }

    public String getWindDirection() {
        return windDirection;
    }

    public EnvironmentSettingEditForm setWindDirection(String windDirection) {
        this.windDirection = windDirection;
        return this;
    }

    public String getCloudMinScope() {
        return cloudMinScope;
    }

    public EnvironmentSettingEditForm setCloudMinScope(String cloudMinScope) {
        this.cloudMinScope = cloudMinScope;
        return this;
    }

    public String getCloudMaxScope() {
        return cloudMaxScope;
    }

    public EnvironmentSettingEditForm setCloudMaxScope(String cloudMaxScope) {
        this.cloudMaxScope = cloudMaxScope;
        return this;
    }

    public String getWaterDensity() {
        return waterDensity;
    }

    public EnvironmentSettingEditForm setWaterDensity(String waterDensity) {
        this.waterDensity = waterDensity;
        return this;
    }

    public String getRainfallHeight() {
        return rainfallHeight;
    }

    public EnvironmentSettingEditForm setRainfallHeight(String rainfallHeight) {
        this.rainfallHeight = rainfallHeight;
        return this;
    }

    public String getRainfallSpeed() {
        return rainfallSpeed;
    }

    public EnvironmentSettingEditForm setRainfallSpeed(String rainfallSpeed) {
        this.rainfallSpeed = rainfallSpeed;
        return this;
    }

    @Override
    public String toString() {
        return "EnvironmentSettingEditForm{" +
                ", scenarioId=" + scenarioId +
                ", coverType='" + coverType + '\'' +
                ", terrainType='" + terrainType + '\'' +
                ", seaThing=" + seaThing +
                ", windSpeed='" + windSpeed + '\'' +
                ", windDirection='" + windDirection + '\'' +
                ", cloudMinScope='" + cloudMinScope + '\'' +
                ", cloudMaxScope='" + cloudMaxScope + '\'' +
                ", waterDensity='" + waterDensity + '\'' +
                ", rainfallHeight='" + rainfallHeight + '\'' +
                ", rainfallSpeed='" + rainfallSpeed + '\'' +
                '}';
    }
}
