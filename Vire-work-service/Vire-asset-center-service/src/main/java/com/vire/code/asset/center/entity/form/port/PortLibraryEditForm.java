package com.vire.code.asset.center.entity.form.port;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PortLibraryEditForm {

    @ApiModelProperty(value = "港口ID")
    private Long id;

    @ApiModelProperty("港口代码")
    private String portCode;

    @ApiModelProperty("港口名称(英文)")
    private String portName;

    @ApiModelProperty("港口名称(中文)")
    private String portNameEn;

    @ApiModelProperty("纬度")
    private BigDecimal latitude;

    @ApiModelProperty("纬度")
    private BigDecimal longitude;

    @ApiModelProperty("国家代码")
    private String countryCode;

    @ApiModelProperty("区域代码")
    private String regionCode;

    @ApiModelProperty(value = "国家(英文)")
    private String countryEn;

    @ApiModelProperty(value = "国家(中文)")
    private String country;

    @ApiModelProperty(value = "区域代码")
    private String regionCodeEn;
}
