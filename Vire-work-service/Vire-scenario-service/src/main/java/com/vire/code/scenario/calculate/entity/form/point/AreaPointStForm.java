package com.vire.code.scenario.calculate.entity.form.point;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 区域采集中心点
 *
 * @author vire
 * @date 2022/8/29 11:39
 */
@ApiModel("区域采集中心点")
public class AreaPointStForm {

    /**
     * 兵力的调姿角度
     */
    @ApiModelProperty("兵力的调姿角度")
    private AltitudeForm actorAdjustAngle;

    /**
     * 天线的调姿角度
     */
    @ApiModelProperty("天线的调姿角度")
    private AltitudeForm atnAdjustAngle;

    /**
     * 兵力位置 经度（度）纬度（度）高（米）
     */
    @ApiModelProperty("兵力位置 经度（度）纬度（度）高（米）")
    private PosPointForm actorPos;

    public AltitudeForm getActorAdjustAngle() {
        return actorAdjustAngle;
    }

    public void setActorAdjustAngle(AltitudeForm actorAdjustAngle) {
        this.actorAdjustAngle = actorAdjustAngle;
    }

    public AltitudeForm getAtnAdjustAngle() {
        return atnAdjustAngle;
    }

    public void setAtnAdjustAngle(AltitudeForm atnAdjustAngle) {
        this.atnAdjustAngle = atnAdjustAngle;
    }

    public PosPointForm getActorPos() {
        return actorPos;
    }

    public void setActorPos(PosPointForm actorPos) {
        this.actorPos = actorPos;
    }
}
