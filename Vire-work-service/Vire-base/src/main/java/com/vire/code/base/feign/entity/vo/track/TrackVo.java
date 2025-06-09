package com.vire.code.base.feign.entity.vo.track;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.List;

/**
 * 轨迹点信息 数据
 *
 * @author vire
 * @date 2022/7/16 14:30
 */
@ApiModel("轨迹点信息 数据Vo")
public class TrackVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 轨迹点信息
     */
    @ApiModelProperty("轨迹点信息")
    private List<DstTrackPointVo> arrOriginTrackPoint;

    public List<DstTrackPointVo> getArrOriginTrackPoint() {
        return arrOriginTrackPoint;
    }

    public void setArrOriginTrackPoint(List<DstTrackPointVo> arrOriginTrackPoint) {
        this.arrOriginTrackPoint = arrOriginTrackPoint;
    }
}
