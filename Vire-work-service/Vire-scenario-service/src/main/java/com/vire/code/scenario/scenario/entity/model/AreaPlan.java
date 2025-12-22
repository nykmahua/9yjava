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
 * 区域规划表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-16 15:22:06
 */
@Data
@TableName("SXD_AREA_PLAN")
@ApiModel(value = "AreaPlan", description = "区域规划表实体类")
public class AreaPlan {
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
     * 想定ID
     */
    @ApiModelProperty("想定ID")
    @TableField("SCENARIO_ID")
    private Long scenarioId;

    /**
     * 左上角经度
     */
    @ApiModelProperty(value = "左上角经度")
    @TableField("LEFT_LONGITUDE")
    private BigDecimal leftLongitude;

    /**
     * 左上角纬度
     */
    @ApiModelProperty(value = "左上角纬度")
    @TableField("LEFT_LATITUDE")
    private BigDecimal leftLatitude;

    /**
     * 网格长度
     */
    @ApiModelProperty(value = "网格长度")
    @TableField("GRID_LENGTH")
    private BigDecimal gridLength;

    /**
     * 横向网格数
     */
    @ApiModelProperty(value = "横向网格数")
    @TableField("CROSSWISE")
    private Integer crosswise;

    /**
     * 纵向网格数
     */
    @ApiModelProperty(value = "纵向网格数")
    @TableField("LENGTHWAYS")
    private Integer lengthways;


    /**
     * 中心经度
     */
    @ApiModelProperty(value = "中心经度")
    private BigDecimal centerLongitude;

    /**
     * 中心纬度
     */
    @ApiModelProperty(value = "中心纬度")
    private BigDecimal centerLatitude;

    /**
     * 最大半径
     */
    @ApiModelProperty(value = "最大半径")
    private BigDecimal maximumRadius;

    /**
     * 最大半径单位
     */
    @ApiModelProperty(value = "最大半径单位")
    private String maximumRadiusUnit;

    /**
     * 最小半径
     */
    @ApiModelProperty(value = "最小半径")
    private BigDecimal minimumRadius;

    /**
     * 最小半径单位
     */
    @ApiModelProperty(value = "最小半径单位")
    private String minimumRadiusUnit;

    /**
     * 横轴长度
     */
    @ApiModelProperty(value = "横轴长度")
    private BigDecimal horizontalLength;

    /**
     * 横轴长度单位
     */
    @ApiModelProperty(value = "横轴长度单位")
    private String horizontalLengthUnit;

    /**
     * 纵轴长度
     */
    @ApiModelProperty(value = "纵轴长度")
    private BigDecimal verticalLength;

    /**
     * 纵轴长度单位
     */
    @ApiModelProperty(value = "纵轴长度单位")
    private String verticalLengthUnit;

    /**
     * 起始角度
     */
    @ApiModelProperty(value = "起始角度")
    private BigDecimal startAngle;

    /**
     * 起始角度单位
     */
    @ApiModelProperty(value = "起始角度单位")
    private String startAngleUnit;

    /**
     * 终止角度
     */
    @ApiModelProperty(value = "终止角度")
    private BigDecimal endAngle;

    /**
     * 终止角度单位
     */
    @ApiModelProperty(value = "终止角度单位")
    private String endAngleUnit;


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

}
