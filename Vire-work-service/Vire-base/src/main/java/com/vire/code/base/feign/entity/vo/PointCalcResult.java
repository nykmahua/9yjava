package com.vire.code.base.feign.entity.vo;

import com.vire.code.base.feign.entity.form.coverage.PosPoint;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author liaojc
 * @date 2024/5/20 17:16
 */
public class PointCalcResult {

    @ApiModelProperty("采集点位置")
    private PosPoint srcpointpos;

    @ApiModelProperty("当前点场强值 dBuV/m")
    private double value;


    @ApiModelProperty("是否跳频")
    private Boolean isUseValue;

    public PosPoint getSrcpointpos() {
        return srcpointpos;
    }

    public void setSrcpointpos(PosPoint srcpointpos) {
        this.srcpointpos = srcpointpos;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    public Boolean getUseValue() {
        return isUseValue;
    }

    public void setUseValue(Boolean useValue) {
        isUseValue = useValue;
    }
}
