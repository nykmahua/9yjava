package com.vire.code.scenario.core.entity.model.scenario;

import com.baomidou.mybatisplus.annotation.*;
import com.vire.code.scenario.core.entity.model.ScenarioBaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 想定平台表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-17 10:02:03
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("SCENARIO_PLATFORM")
@ApiModel(value = "ScenarioPlatform", description = "想定平台表实体类")
public class ScenarioPlatform extends ScenarioBaseEntity {
    /**
     * 平台名称
     */
    @ApiModelProperty("平台名称")
    @TableField("PLATFORM_NAME")
    private String platformName;

    /**
     * 平台类型
     */
    @ApiModelProperty("平台类型")
    @TableField("PLATFORM_TYPE")
    private String platformType;

    /**
     * 阵营
     */
    @ApiModelProperty("阵营")
    @TableField("CAMP")
    private String camp;

    /**
     * 经度
     */
    @ApiModelProperty("经度")
    @TableField("LONGITUDE")
    private BigDecimal longitude;

    /**
     * 经度单位
     */
    @ApiModelProperty("经度单位")
    @TableField("LONGITUDE_UNIT")
    private String longitudeUnit;

    /**
     * 纬度
     */
    @ApiModelProperty("纬度")
    @TableField("LATITUDE")
    private BigDecimal latitude;

    /**
     * 纬度单位
     */
    @ApiModelProperty(value = "纬度单位")
    @TableField("LATITUDE_UNIT")
    private String latitudeUnit;

    /**
     * 高度
     */
    @ApiModelProperty("高度")
    @TableField("ALTITUDE")
    private BigDecimal altitude;

    /**
     * 高度单位
     */
    @ApiModelProperty(value = "高度单位")
    @TableField("ALTITUDE_UNIT")
    private String altitudeUnit;

    /**
     * 高度参考
     */
    @ApiModelProperty("高度参考")
    @TableField("ALTITUDE_REFERENCE")
    private String altitudeReference;

    /**
     * 偏航角
     */
    @ApiModelProperty(value = "偏航角")
    @TableField("HEADING")
    private BigDecimal heading;

    /**
     * 偏航角单位
     */
    @ApiModelProperty(value = "偏航角单位")
    @TableField("HEADING_UNIT")
    private String headingUnit;

    /**
     * 滚转角
     */
    @ApiModelProperty(value = "滚转角")
    @TableField("ROLL")
    private BigDecimal roll;

    /**
     * 滚转角单位
     */
    @ApiModelProperty(value = "滚转角单位")
    @TableField("ROLL_UNIT")
    private String rollUnit;

    /**
     * 俯仰角
     */
    @ApiModelProperty(value = "俯仰角")
    @TableField("PITCH")
    private BigDecimal pitch;

    /**
     * 俯仰角单位
     */
    @ApiModelProperty(value = "俯仰角单位")
    @TableField("PITCH_UNIT")
    private String pitchUnit;

    /**
     * 图标
     */
    @ApiModelProperty(value = "图标")
    @TableField("ICON")
    private String icon;

    @ApiModelProperty(value = "平台类型ID")
    @TableField("PLATFORM_TYPE_ID")
    private Long platformTypeId;

    @ApiModelProperty(value = "兵力编成ID")
    @TableField("FORCE_COMPOSITION_ID")
    private Long forceCompositionId;
}
