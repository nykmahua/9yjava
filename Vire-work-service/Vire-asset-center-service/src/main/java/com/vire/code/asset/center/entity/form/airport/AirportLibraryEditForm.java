package com.vire.code.asset.center.entity.form.airport;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AirportLibraryEditForm {

    private Long id;

    @ApiModelProperty(value = "识别码")
    private String ident;

    @ApiModelProperty(value = "机场类型")
    private String airportType;

    @ApiModelProperty(value = "机场名称(中文)")
    private String airportName;

    @ApiModelProperty(value = "纬度")
    private BigDecimal latitude;

    @ApiModelProperty(value = "经度")
    private BigDecimal longitude;

    @ApiModelProperty(value = "高度")
    private BigDecimal altitude;

    @ApiModelProperty(value = "州")
    private String continent;

    @ApiModelProperty(value = "国家(中文)")
    private String country;

    @ApiModelProperty(value = "区域")
    private String region;

    @ApiModelProperty(value = "城市")
    private String municipality;

    @ApiModelProperty(value = "GPS编码")
    private String gpsCode;

    @ApiModelProperty(value = "LOCAL编码")
    private String localCode;

    @ApiModelProperty(value = "主页链接")
    private String homeLink;

    @ApiModelProperty(value = "维基百科链接")
    private String wikipediaLink;

    @ApiModelProperty(value = "关键字")
    private String keywords;

    @ApiModelProperty(value = "逻辑删除")
    private String isDelete;

    @ApiModelProperty(value = "国家(英文)")
    private String countryEn;

    @ApiModelProperty(value = "机场名称(英文)")
    private String airportNameEn;

    @ApiModelProperty(value = "州(英文)")
    private String continentEn;

    @ApiModelProperty(value = "城市(英文)")
    private String municipalityEn;

    @ApiModelProperty(value = "定期航班")
    private String scheduledService;

    @ApiModelProperty(value = "国际民航组织代码")
    private String icaoCode;

    @ApiModelProperty(value = "国际航空运输协会代码")
    private String iataCode;

    @ApiModelProperty(value = "区域")
    private String regionEn;

    @ApiModelProperty(value = "类型(用于区分大型机场，中型机场等)")
    private String type;
}
