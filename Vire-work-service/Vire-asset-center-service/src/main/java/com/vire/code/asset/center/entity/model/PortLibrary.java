package com.vire.code.asset.center.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import com.vire.code.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * <p>
 * 港口库表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-21 16:43:23
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("PORT_LIBRARY")
@ApiModel(value = "PortLibrary", description = "港口库表实体类")
public class PortLibrary extends BaseEntity {

    /**
     * 港口代码
     */
    @ApiModelProperty("港口代码")
    @TableField("PORT_CODE")
    private String portCode;


    /**
     * 港口名称(英文)
     */
    @ApiModelProperty("港口名称(英文)")
    @TableField("PORT_NAME")
    private String portName;


    /**
     * 港口名称(中文)
     */
    @ApiModelProperty("港口名称(中文)")
    @TableField("PORT_NAME_EN")
    private String portNameEn;


    /**
     * 纬度
     */
    @ApiModelProperty("纬度")
    @TableField("LATITUDE")
    private BigDecimal latitude;


    /**
     * 纬度
     */
    @ApiModelProperty("纬度")
    @TableField("LONGITUDE")
    private BigDecimal longitude;


    /**
     * 国家(英文)
     */
    @ApiModelProperty("国家(英文)")
    @TableField("COUNTRY_EN")
    private String countryEn;


    /**
     * 区域代码
     */
    @ApiModelProperty("区域代码")
    @TableField("REGION_CODE")
    private String regionCode;


    /**
     * 国家(中文)
     */
    @ApiModelProperty("国家(中文)")
    @TableField("COUNTRY")
    private String country;


    /**
     * 区域代码
     */
    @ApiModelProperty("区域代码")
    @TableField("REGION_CODE_EN")
    private String regionCodeEn;
}
