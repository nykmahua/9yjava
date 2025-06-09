package com.vire.code.scenario.calculate.entity.form.track;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;


/** 轨迹计算 计算参数Form
 * @author vire
 * @date 2022/7/16 10:18
 */
@ApiModel("轨迹计算 计算参数Form")
public class TrackDataForm {

    @ApiModelProperty("平台ID")
    private Long moduleId;
    /**
     * 对应的平台的类型
     */
    @ApiModelProperty(value = "对应的平台的类型"  )
    private String strPlatType;
    /**
     * 轨迹类型 TODO:后面要补充不同的类型的不同的输入结构体
     */
    @ApiModelProperty(value = "轨迹类型"  )
    private Integer nTrackType;
    /**
     * 总采样时间 秒 至少要大于 2*stepTime
     */
    @ApiModelProperty(value = "总采样时间"  )
    private Integer totalTime;
    /**
     * 采样时间 秒 > 0
     */
    @ApiModelProperty(value = "采样时间"  )
    private Integer stepTime;

    @ApiModelProperty("原始轨迹信息及时间和速度")
    private List<OriginTrackPointForm> arrOriginTrackPoint;

    public Long getModuleId() {
        return moduleId;
    }

    public void setModuleId(Long moduleId) {
        this.moduleId = moduleId;
    }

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

    public List<OriginTrackPointForm> getArrOriginTrackPoint() {
        return arrOriginTrackPoint;
    }

    public void setArrOriginTrackPoint(List<OriginTrackPointForm> arrOriginTrackPoint) {
        this.arrOriginTrackPoint = arrOriginTrackPoint;
    }
}
