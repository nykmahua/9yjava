package com.vire.code.base.feign.entity.vo.matrix.children;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.List;


/**
 * 互调干扰记录VO
 *
 * @author vire
 * @date 2022-09-01 14:06:25
 */
@ApiModel("互调干扰记录VO")
public class IMJamMarginRecdVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 频点数为两个或者三个
     *
     * @author vire
     * @date 2022-09-01 14:06:25
     */
    @ApiModelProperty("频点数为两个或者三个")
    @JsonProperty("IMGenFreqVec")
    private List<TransPointVo> imGenFreqVec;

    /**
     * 互调干扰产生的新的频率
     *
     * @author vire
     * @date 2022-09-01 14:06:25
     */
    @ApiModelProperty("互调干扰产生的新的频率")
    @JsonProperty("newFreq")
    private Double newFreq;

    /**
     * 干扰余量
     *
     * @author vire
     * @date 2022-09-01 14:06:25
     */
    @ApiModelProperty("干扰余量")
    @JsonProperty("jamMargin")
    private Double jamMargin;

    public List<TransPointVo> getImGenFreqVec() {
        return imGenFreqVec;
    }

    public IMJamMarginRecdVo setImGenFreqVec(List<TransPointVo> imGenFreqVec) {
        this.imGenFreqVec = imGenFreqVec;
        return this;
    }

    public Double getNewFreq() {
        return newFreq;
    }

    public IMJamMarginRecdVo setNewFreq(Double newFreq) {
        this.newFreq = newFreq;
        return this;
    }

    public Double getJamMargin() {
        return jamMargin;
    }

    public IMJamMarginRecdVo setJamMargin(Double jamMargin) {
        this.jamMargin = jamMargin;
        return this;
    }

}