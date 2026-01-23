package com.vire.code.base.entity.vo.hg;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 恒歌 地理位置 VO
 */

@Data
public class HGPoiVO {

    @ApiModelProperty(value = "POI名称")
    private String name;

    @ApiModelProperty(value = "经度")
    private BigDecimal longitude;

    @ApiModelProperty(value = "纬度")
    private BigDecimal latitude;

    @ApiModelProperty(value = "距离当前点的位置")
    private BigDecimal distance;

    @ApiModelProperty(value = "地址")
    private String address;

    @ApiModelProperty(value = "电话")
    private String phone;
}
