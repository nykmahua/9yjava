package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * <p>
 * 环境配置表 插入表单对象
 * </p>
 *
 * @author vire
 * @since 2024-05-20 15:35:33
 */
@ApiModel(value = "环境配置表插入表单对象", description = "环境配置表插入表单")
public class EnvironmentSettingAddForm implements Serializable {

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

    public EnvironmentSettingAddForm setScenarioId(Long scenarioId) {
        this.scenarioId = scenarioId;
        return this;
    }

    public String getCoverType() {
        return coverType;
    }

    public EnvironmentSettingAddForm setCoverType(String coverType) {
        this.coverType = coverType;
        return this;
    }

    public String getTerrainType() {
        return terrainType;
    }

    public EnvironmentSettingAddForm setTerrainType(String terrainType) {
        this.terrainType = terrainType;
        return this;
    }

    public Integer getSeaThing() {
        return seaThing;
    }

    public EnvironmentSettingAddForm setSeaThing(Integer seaThing) {
        this.seaThing = seaThing;
        return this;
    }

    public String getWindSpeed() {
        return windSpeed;
    }

    public EnvironmentSettingAddForm setWindSpeed(String windSpeed) {
        this.windSpeed = windSpeed;
        return this;
    }

    public String getWindDirection() {
        return windDirection;
    }

    public EnvironmentSettingAddForm setWindDirection(String windDirection) {
        this.windDirection = windDirection;
        return this;
    }

    public String getCloudMinScope() {
        return cloudMinScope;
    }

    public EnvironmentSettingAddForm setCloudMinScope(String cloudMinScope) {
        this.cloudMinScope = cloudMinScope;
        return this;
    }

    public String getCloudMaxScope() {
        return cloudMaxScope;
    }

    public EnvironmentSettingAddForm setCloudMaxScope(String cloudMaxScope) {
        this.cloudMaxScope = cloudMaxScope;
        return this;
    }

    public String getWaterDensity() {
        return waterDensity;
    }

    public EnvironmentSettingAddForm setWaterDensity(String waterDensity) {
        this.waterDensity = waterDensity;
        return this;
    }

    public String getRainfallHeight() {
        return rainfallHeight;
    }

    public EnvironmentSettingAddForm setRainfallHeight(String rainfallHeight) {
        this.rainfallHeight = rainfallHeight;
        return this;
    }

    public String getRainfallSpeed() {
        return rainfallSpeed;
    }

    public EnvironmentSettingAddForm setRainfallSpeed(String rainfallSpeed) {
        this.rainfallSpeed = rainfallSpeed;
        return this;
    }

    @Override
    public String toString() {
        return "EnvironmentSettingAddForm{" +
                "scenarioId=" + scenarioId +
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
