package com.vire.code.asset.center.entity.vo.route;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel(value = "航迹表Vo对象", description = "航迹表")
public class RouteLibraryWayPointVO {

    private Long id;

    /**
     * 名称
     */
    @ApiModelProperty("名称")
    private String wayPointName;

    /**
     * 经度
     */
    @ApiModelProperty("经度")
    private BigDecimal longitude;

    /**
     * 纬度
     */
    @ApiModelProperty("纬度")
    private BigDecimal latitude;

    /**
     * 高度
     */
    @ApiModelProperty("高度")
    private String height;

    /**
     * 高度参考
     */
    @ApiModelProperty(value = "高度参考")
    private String altitudeReference;
}
