package com.vire.code.asset.center.entity.form.airport;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AirportLibraryAddForm {

    @ApiModelProperty("识别码")
    private String ident;

    @ApiModelProperty("机场类型")
    private String airportType;

    @ApiModelProperty("机场名称")
    private String airportName;

    @ApiModelProperty(value = "机场名称(英文)")
    private String airportNameEn;

    @ApiModelProperty("纬度")
    private BigDecimal latitude;

    @ApiModelProperty("经度")
    private BigDecimal longitude;

    @ApiModelProperty("高度")
    private BigDecimal altitude;

    @ApiModelProperty("州")
    private String continent;

    @ApiModelProperty(value = "州(英文)")
    private String continentEn;

    @ApiModelProperty("国家")
    private String country;

    @ApiModelProperty(value = "国家(英文)")
    private String countryEn;

    @ApiModelProperty("区域")
    private String region;

    @ApiModelProperty("城市")
    private String municipality;

    @ApiModelProperty(value = "城市(英文)")
    private String municipalityEn;

    @ApiModelProperty("GPS编码")
    private String gpsCode;

    @ApiModelProperty("LOCAL编码")
    private String localCode;

    @ApiModelProperty("主页链接")
    private String homeLink;

    @ApiModelProperty("维基百科链接")
    private String wikipediaLink;

    @ApiModelProperty("关键字")
    private String keywords;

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
