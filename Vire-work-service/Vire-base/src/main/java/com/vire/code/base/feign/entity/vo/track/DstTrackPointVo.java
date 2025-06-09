package com.vire.code.base.feign.entity.vo.track;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 轨迹点信息
 *
 * @author vire
 * @date 2022/7/16 14:29
 */
@ApiModel("轨迹点信息Vo")
public class DstTrackPointVo {

    /**
     * 时间
     */
    @ApiModelProperty("时间")
    private Integer time;

    /**
     * 轨迹点
     */
    @ApiModelProperty("轨迹点")
    private LatLongHeightVo latLongHeight;

    public Integer getTime() {
        return time;
    }

    public void setTime(Integer time) {
        this.time = time;
    }

    public LatLongHeightVo getLatLongHeight() {
        return latLongHeight;
    }

    public void setLatLongHeight(LatLongHeightVo latLongHeight) {
        this.latLongHeight = latLongHeight;
    }
}
