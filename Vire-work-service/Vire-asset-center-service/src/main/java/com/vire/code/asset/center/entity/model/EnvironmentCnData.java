package com.vire.code.asset.center.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.vire.code.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 环境数据实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-04-22 13:48:47
 */
@Data
@TableName("ENVIRONMENT_CN_DATA")
@ApiModel(value = "EnvironmentCnData", description = "环境数据实体类")
public class EnvironmentCnData {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;


    /**
     * 经度
     */
    @ApiModelProperty("经度")
    @TableField("LONGITUDE")
    private BigDecimal longitude;


    /**
     * 纬度
     */
    @ApiModelProperty("纬度")
    @TableField("LATITUDE")
    private BigDecimal latitude;


    /**
     * 气温
     */
    @ApiModelProperty("气温")
    @TableField("AIR_TEMPERATURE")
    private BigDecimal airTemperature;


    /**
     * 降水量
     */
    @ApiModelProperty("降水量")
    @TableField("WATER_CONTENT")
    private BigDecimal waterContent;


    /**
     * 记录时间
     */
    @ApiModelProperty("记录时间")
    @TableField("OBS_TIME")
    private LocalDateTime obsTime;

    @ApiModelProperty(value = "高度")
    @TableField("ALTITUDE")
    private BigDecimal altitude;

    @ApiModelProperty(value = "相对湿度")
    @TableField("HUMIDITY")
    private BigDecimal humidity;

}
