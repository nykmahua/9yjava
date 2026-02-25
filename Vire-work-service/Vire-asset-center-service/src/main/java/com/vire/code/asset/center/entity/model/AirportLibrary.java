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
 * 机场库表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-21 16:43:23
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("AIRPORT_LIBRARY")
@ApiModel(value = "AirportLibrary", description = "机场库表实体类")
public class AirportLibrary extends BaseEntity {

    /**
     * 识别码
     */
    @ApiModelProperty("识别码")
    @TableField("IDENT")
    private String ident;


    /**
     * 机场类型
     */
    @ApiModelProperty("机场类型")
    @TableField("AIRPORT_TYPE")
    private String airportType;


    /**
     * 机场名称(中文)
     */
    @ApiModelProperty("机场名称(中文)")
    @TableField("AIRPORT_NAME")
    private String airportName;


    /**
     * 纬度
     */
    @ApiModelProperty("纬度")
    @TableField("LATITUDE")
    private BigDecimal latitude;


    /**
     * 经度
     */
    @ApiModelProperty("经度")
    @TableField("LONGITUDE")
    private BigDecimal longitude;


    /**
     * 高度
     */
    @ApiModelProperty("高度")
    @TableField("ALTITUDE")
    private BigDecimal altitude;


    /**
     * 州
     */
    @ApiModelProperty("州")
    @TableField("CONTINENT")
    private String continent;


    /**
     * 国家(中文)
     */
    @ApiModelProperty("国家(中文)")
    @TableField("COUNTRY")
    private String country;


    /**
     * 区域
     */
    @ApiModelProperty("区域")
    @TableField("REGION")
    private String region;


    /**
     * 城市
     */
    @ApiModelProperty("城市")
    @TableField("MUNICIPALITY")
    private String municipality;


    /**
     * GPS编码
     */
    @ApiModelProperty("GPS编码")
    @TableField("GPS_CODE")
    private String gpsCode;


    /**
     * LOCAL编码
     */
    @ApiModelProperty("LOCAL编码")
    @TableField("LOCAL_CODE")
    private String localCode;


    /**
     * 主页链接
     */
    @ApiModelProperty("主页链接")
    @TableField("HOME_LINK")
    private String homeLink;


    /**
     * 维基百科链接
     */
    @ApiModelProperty("维基百科链接")
    @TableField("WIKIPEDIA_LINK")
    private String wikipediaLink;


    /**
     * 关键字
     */
    @ApiModelProperty("关键字")
    @TableField("KEYWORDS")
    private String keywords;


    /**
     * 国家(英文)
     */
    @ApiModelProperty("国家(英文)")
    @TableField("COUNTRY_EN")
    private String countryEn;


    /**
     * 机场名称(英文)
     */
    @ApiModelProperty("机场名称(英文)")
    @TableField("AIRPORT_NAME_EN")
    private String airportNameEn;


    /**
     * 州(英文)
     */
    @ApiModelProperty("州(英文)")
    @TableField("CONTINENT_EN")
    private String continentEn;


    /**
     * 城市(英文)
     */
    @ApiModelProperty("城市(英文)")
    @TableField("MUNICIPALITY_EN")
    private String municipalityEn;


    /**
     * 定期航班
     */
    @ApiModelProperty("定期航班")
    @TableField("SCHEDULED_SERVICE")
    private String scheduledService;


    /**
     * 国际民航组织代码
     */
    @ApiModelProperty("国际民航组织代码")
    @TableField("ICAO_CODE")
    private String icaoCode;


    /**
     * 国际航空运输协会代码
     */
    @ApiModelProperty("国际航空运输协会代码")
    @TableField("IATA_CODE")
    private String iataCode;


    /**
     * 区域
     */
    @ApiModelProperty("区域")
    @TableField("REGION_EN")
    private String regionEn;


    /**
     * 类型(用于区分大型机场，中型机场等)
     */
    @ApiModelProperty("类型(用于区分大型机场，中型机场等)")
    @TableField("TYPE")
    private String type;
}
