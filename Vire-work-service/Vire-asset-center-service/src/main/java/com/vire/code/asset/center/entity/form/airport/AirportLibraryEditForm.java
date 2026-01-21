package com.vire.code.asset.center.entity.form.airport;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AirportLibraryEditForm {

    @ApiModelProperty(value = "机场库ID")
    private Long id;

    @ApiModelProperty("识别码")
    private String ident;

    @ApiModelProperty("机场类型")
    private String airportType;

    @ApiModelProperty("机场名称")
    private String airportName;

    @ApiModelProperty("纬度")
    private BigDecimal latitude;

    @ApiModelProperty("经度")
    private BigDecimal longitude;

    @ApiModelProperty("高度")
    private BigDecimal altitude;

    @ApiModelProperty("州")
    private String continent;

    @ApiModelProperty("国家")
    private String country;

    @ApiModelProperty("区域")
    private String region;

    @ApiModelProperty("城市")
    private String municipality;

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
}
