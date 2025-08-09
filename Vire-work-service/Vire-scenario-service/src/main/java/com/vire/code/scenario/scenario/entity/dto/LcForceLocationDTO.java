package com.vire.code.scenario.scenario.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class LcForceLocationDTO {

    /**
     * 驻地信息ID
     */
    @ApiModelProperty("驻地信息-驻地信息ID")
    private Long id;

    /**
     * 驻地信息-驻地位置
     */
    @ApiModelProperty("驻地信息-驻地位置")
    private String stationLocation;

    /**
     * 驻地名称
     */
    @ApiModelProperty("驻地信息-驻地名称")
    private String locationName;

    /**
     * 驻地类型
     */
    @ApiModelProperty("驻地信息-驻地类型")
    private String locationType;

    /**
     * 驻地类型
     */
    @ApiModelProperty("驻地信息-驻地地址")
    private String locationAddress;

    /**
     * 经度
     */
    @ApiModelProperty("驻地信息-经度")
    private String lon;

    /**
     * 纬度
     */
    @ApiModelProperty("驻地信息-纬度")
    private String lat;


}

