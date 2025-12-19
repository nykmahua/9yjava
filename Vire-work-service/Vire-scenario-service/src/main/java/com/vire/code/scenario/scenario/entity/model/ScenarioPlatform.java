package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 想定平台表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-17 10:02:03
 */
@Data
@TableName("SXD_SCENARIO_PLATFORM")
@ApiModel(value = "ScenarioPlatform", description = "想定平台表实体类")
public class ScenarioPlatform {
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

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

    /**
     * 想定ID
     */
    @ApiModelProperty("想定ID")
    @TableField("SCENARIO_ID")
    private Long scenarioId;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    /**
     * 修改时间
     */
    @ApiModelProperty("修改时间")
    @TableField(value = "UPDATED_TIME", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    /**
     * 创建人
     */
    @ApiModelProperty("创建人")
    @TableField(value = "CREATED_BY", fill = FieldFill.INSERT)
    private String createdBy;

    /**
     * 修改人
     */
    @ApiModelProperty("修改人")
    @TableField(value = "UPDATED_BY", fill = FieldFill.INSERT_UPDATE)
    private String updatedBy;

    /**
     * 逻辑删除
     */
    @ApiModelProperty("逻辑删除")
    @TableField("IS_DELETE")
    private String isDelete;

}
