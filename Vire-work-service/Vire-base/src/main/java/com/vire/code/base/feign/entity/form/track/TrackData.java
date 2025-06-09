package com.vire.code.base.feign.entity.form.track;

import java.util.List;

/** 计算参数
 * @author vire
 * @date 2022/7/16 14:20
 */
public class TrackData {
    /**
     * 对应的平台的类型
     */
    private String strPlatType;
    /**
     * 轨迹类型 TODO:后面要补充不同的类型的不同的输入结构体
     */
    private Integer nTrackType;
    /**
     * 总采样时间 秒 至少要大于 2*stepTime
     */
    private Integer totalTime;
    /**
     * 采样时间 秒 > 0
     */
    private Integer stepTime;

    /**
     * 需要进行计算的轨迹点
     */
    private List<OriginTrackPoint> arrOriginTrackPoint;

    public String getStrPlatType() {
        return strPlatType;
    }

    public void setStrPlatType(String strPlatType) {
        this.strPlatType = strPlatType;
    }

    public Integer getnTrackType() {
        return nTrackType;
    }

    public void setnTrackType(Integer nTrackType) {
        this.nTrackType = nTrackType;
    }

    public Integer getTotalTime() {
        return totalTime;
    }

    public void setTotalTime(Integer totalTime) {
        this.totalTime = totalTime;
    }

    public Integer getStepTime() {
        return stepTime;
    }

    public void setStepTime(Integer stepTime) {
        this.stepTime = stepTime;
    }

    public List<OriginTrackPoint> getArrOriginTrackPoint() {
        return arrOriginTrackPoint;
    }

    public void setArrOriginTrackPoint(List<OriginTrackPoint> arrOriginTrackPoint) {
        this.arrOriginTrackPoint = arrOriginTrackPoint;
    }
}
