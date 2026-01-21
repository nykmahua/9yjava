package com.vire.code.scenario.core.entity.model.scenario;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 全局区域规划表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 17:52:39
 */
@Data
@TableName("SCENARIO_GLOBAL_AREA_PLAN")
@ApiModel(value = "ScenarioGlobalAreaPlan", description = "全局区域规划表实体类")
public class ScenarioGlobalAreaPlan {
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 区域名称
     */
    @ApiModelProperty("区域名称")
    @TableField("AREA_NAME")
    private String areaName;

    /**
     * 区域类型
     */
    @ApiModelProperty("区域类型")
    @TableField("AREA_TYPE")
    private String areaType;

    /**
     * 最小高度
     */
    @ApiModelProperty("最小高度")
    @TableField("MIN_ALTITUDE")
    private BigDecimal minAltitude;

    /**
     * 最小高度单位
     */
    @ApiModelProperty("最小高度单位")
    @TableField("MIN_ALTITUDE_UNIT")
    private String minAltitudeUnit;

    /**
     * 最大高度
     */
    @ApiModelProperty("最大高度")
    @TableField("MAX_ALTITUDE")
    private BigDecimal maxAltitude;

    /**
     * 最大高度单位
     */
    @ApiModelProperty("最大高度单位")
    @TableField("MAX_ALTITUDE_UNIT")
    private String maxAltitudeUnit;

    /**
     * 方位角
     */
    @ApiModelProperty("方位角")
    @TableField("AZIMUTH")
    private BigDecimal azimuth;

    /**
     * 方位角单位
     */
    @ApiModelProperty("方位角单位")
    @TableField("AZIMUTH_UNIT")
    private String azimuthUnit;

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
     * 是否删除
     */
    @ApiModelProperty("是否删除")
    @TableField("IS_DELETE")
    private String isDelete;

    /**
     * 填充颜色
     */
    @ApiModelProperty("填充颜色")
    @TableField("FILL_COLOR")
    private String fillColor;

    /**
     * 边界颜色
     */
    @ApiModelProperty("边界颜色")
    @TableField("BOUNDARY_COLOR")
    private String boundaryColor;

    /**
     * 左上角经度
     */
    @ApiModelProperty("左上角经度")
    @TableField("LEFT_LONGITUDE")
    private BigDecimal leftLongitude;

    /**
     * 左上角纬度
     */
    @ApiModelProperty("左上角纬度")
    @TableField("LEFT_LATITUDE")
    private BigDecimal leftLatitude;

    /**
     * 网格长度
     */
    @ApiModelProperty("网格长度")
    @TableField("GRID_LENGTH")
    private BigDecimal gridLength;

    /**
     * 横轴网格数
     */
    @ApiModelProperty("横轴网格数")
    @TableField("CROSSWISE")
    private Integer crosswise;

    /**
     * 纵向网格数
     */
    @ApiModelProperty("纵向网格数")
    @TableField("LENGTHWAYS")
    private Integer lengthways;

    /**
     * 中心经度
     */
    @ApiModelProperty("中心经度")
    @TableField("CENTER_LONGITUDE")
    private BigDecimal centerLongitude;

    /**
     * 中心纬度
     */
    @ApiModelProperty("中心纬度")
    @TableField("CENTER_LATITUDE")
    private BigDecimal centerLatitude;

    /**
     * 最大半径
     */
    @ApiModelProperty("最大半径")
    @TableField("MAXIMUM_RADIUS")
    private BigDecimal maximumRadius;

    /**
     * 最大半径单位
     */
    @ApiModelProperty("最大半径单位")
    @TableField("MAXIMUM_RADIUS_UNIT")
    private String maximumRadiusUnit;

    /**
     * 横轴长度
     */
    @ApiModelProperty("横轴长度")
    @TableField("HORIZONTAL_LENGTH")
    private BigDecimal horizontalLength;

    /**
     * 横轴长度单位
     */
    @ApiModelProperty("横轴长度单位")
    @TableField("HORIZONTAL_LENGTH_UNIT")
    private String horizontalLengthUnit;

    /**
     * 纵轴长度
     */
    @ApiModelProperty("纵轴长度")
    @TableField("VERTICAL_LENGTH")
    private BigDecimal verticalLength;

    /**
     * 纵轴长度单位
     */
    @ApiModelProperty("纵轴长度单位")
    @TableField("VERTICAL_LENGTH_UNIT")
    private String verticalLengthUnit;

    /**
     * 起始角度
     */
    @ApiModelProperty("起始角度")
    @TableField("START_ANGLE")
    private BigDecimal startAngle;

    /**
     * 起始角度单位
     */
    @ApiModelProperty("起始角度单位")
    @TableField("START_ANGLE_UNIT")
    private String startAngleUnit;

    /**
     * 终止角度
     */
    @ApiModelProperty("终止角度")
    @TableField("END_ANGLE")
    private BigDecimal endAngle;

    /**
     * 终止角度单位
     */
    @ApiModelProperty("终止角度单位")
    @TableField("END_ANGLE_UNIT")
    private String endAngleUnit;

    /**
     * 最小半径
     */
    @ApiModelProperty("最小半径")
    @TableField("MINIMUM_RADIUS")
    private BigDecimal minimumRadius;

    /**
     * 最小半径单位
     */
    @ApiModelProperty("最小半径单位")
    @TableField("MINIMUM_RADIUS_UNIT")
    private String minimumRadiusUnit;

}
