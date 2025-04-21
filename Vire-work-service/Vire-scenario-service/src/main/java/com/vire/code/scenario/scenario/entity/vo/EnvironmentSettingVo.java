package com.vire.code.scenario.scenario.entity.vo;

import com.vire.code.entity.vo.BaseQueryVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * <p>
 * 环境配置表 VO 实体类
 * </p>
 *
 * @author vire
 * @since 2024-05-20 15:35:33
 */
@ApiModel(value = "环境配置表Vo对象", description = "环境配置表")
public class EnvironmentSettingVo extends BaseQueryVo {

    /**
     * 主键
     */
    @ApiModelProperty("主键")
    private Long id;

    /**
     * 想定ID
     */
    @ApiModelProperty("想定ID")
    private Long scenarioId;

    /**
     * 地表覆盖类型
     */
    @ApiModelProperty("地表覆盖类型")
    private String coverType;

    /**
     * 地形类型
     */
    @ApiModelProperty("地形类型")
    private String terrainType;

    /**
     * 海况
     */
    @ApiModelProperty("海况")
    private Integer seaThing;

    /**
     * 风速
     */
    @ApiModelProperty("风速")
    private String windSpeed;

    /**
     * 风向
     */
    @ApiModelProperty("风向")
    private String windDirection;

    /**
     * 云层最小范围
     */
    @ApiModelProperty("云层最小范围")
    private String cloudMinScope;

    /**
     * 云层最大范围
     */
    @ApiModelProperty("云层最大范围")
    private String cloudMaxScope;

    /**
     * 含水密度
     */
    @ApiModelProperty("含水密度")
    private String waterDensity;

    /**
     * 降雨高度
     */
    @ApiModelProperty("降雨高度")
    private String rainfallHeight;

    /**
     * 降雨速度
     */
    @ApiModelProperty("降雨速度")
    private String rainfallSpeed;

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public EnvironmentSettingVo setId(Long id) {
        this.id = id;
        return this;
    }

    public Long getScenarioId() {
        return scenarioId;
    }

    public EnvironmentSettingVo setScenarioId(Long scenarioId) {
        this.scenarioId = scenarioId;
        return this;
    }

    public String getCoverType() {
        return coverType;
    }

    public EnvironmentSettingVo setCoverType(String coverType) {
        this.coverType = coverType;
        return this;
    }

    public String getTerrainType() {
        return terrainType;
    }

    public EnvironmentSettingVo setTerrainType(String terrainType) {
        this.terrainType = terrainType;
        return this;
    }

    public Integer getSeaThing() {
        return seaThing;
    }

    public EnvironmentSettingVo setSeaThing(Integer seaThing) {
        this.seaThing = seaThing;
        return this;
    }

    public String getWindSpeed() {
        return windSpeed;
    }

    public EnvironmentSettingVo setWindSpeed(String windSpeed) {
        this.windSpeed = windSpeed;
        return this;
    }

    public String getWindDirection() {
        return windDirection;
    }

    public EnvironmentSettingVo setWindDirection(String windDirection) {
        this.windDirection = windDirection;
        return this;
    }

    public String getCloudMinScope() {
        return cloudMinScope;
    }

    public EnvironmentSettingVo setCloudMinScope(String cloudMinScope) {
        this.cloudMinScope = cloudMinScope;
        return this;
    }

    public String getCloudMaxScope() {
        return cloudMaxScope;
    }

    public EnvironmentSettingVo setCloudMaxScope(String cloudMaxScope) {
        this.cloudMaxScope = cloudMaxScope;
        return this;
    }

    public String getWaterDensity() {
        return waterDensity;
    }

    public EnvironmentSettingVo setWaterDensity(String waterDensity) {
        this.waterDensity = waterDensity;
        return this;
    }

    public String getRainfallHeight() {
        return rainfallHeight;
    }

    public EnvironmentSettingVo setRainfallHeight(String rainfallHeight) {
        this.rainfallHeight = rainfallHeight;
        return this;
    }

    public String getRainfallSpeed() {
        return rainfallSpeed;
    }

    public EnvironmentSettingVo setRainfallSpeed(String rainfallSpeed) {
        this.rainfallSpeed = rainfallSpeed;
        return this;
    }

    @Override
    public String toString() {
        return "EnvironmentSettingVo{" +
                "id=" + id +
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
