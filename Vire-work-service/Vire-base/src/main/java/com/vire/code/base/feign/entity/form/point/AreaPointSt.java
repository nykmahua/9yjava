package com.vire.code.base.feign.entity.form.point;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 区域采集中心点
 *
 * @author vire
 * @date 2022/8/29 11:39
 */
@ApiModel("区域采集中心点")
public class AreaPointSt {

    /**
     * 兵力的调姿角度
     */
    @ApiModelProperty("兵力的调姿角度")
    private Altitude actorAdjustAngle;

    /**
     * 天线的调姿角度
     */
    @ApiModelProperty("天线的调姿角度")
    @JsonProperty("AtnAdjustAngle")
    private Altitude atnAdjustAngle;

    /**
     * 兵力位置 经度（度）纬度（度）高（米）
     */
    @ApiModelProperty("兵力位置 经度（度）纬度（度）高（米）")
    private PosPoint actorPos;

    public Altitude getActorAdjustAngle() {
        return actorAdjustAngle;
    }

    public void setActorAdjustAngle(Altitude actorAdjustAngle) {
        this.actorAdjustAngle = actorAdjustAngle;
    }

    public Altitude getAtnAdjustAngle() {
        return atnAdjustAngle;
    }

    public void setAtnAdjustAngle(Altitude atnAdjustAngle) {
        this.atnAdjustAngle = atnAdjustAngle;
    }

    public PosPoint getActorPos() {
        return actorPos;
    }

    public void setActorPos(PosPoint actorPos) {
        this.actorPos = actorPos;
    }
}
