package com.vire.code.base.feign.entity.vo.matrix.children;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;


/**
 * 干扰余量VO
 *
 * @author vire
 * @date 2022-09-01 10:51:47
 */
@ApiModel("干扰余量VO")
public class TransPointMarginVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * MHz（输入）
     *
     * @author vire
     * @date 2022-09-01 10:51:47
     */
    @ApiModelProperty("MHz（输入）")
    @JsonProperty("frePoint")
    private Double frePoint;

    /**
     * dBm（输入）
     *
     * @author vire
     * @date 2022-09-01 10:51:47
     */
    @ApiModelProperty("dBm（输入）")
    @JsonProperty("power")
    private Double power;

    /**
     * 干扰类型（存计算结果）基波干扰:enumFIM=0;发射机干扰:enumTIM=1;接收机干扰:enumRIM=2;杂波干扰:enumSIM=3;enumABANDON=4;
     *
     * @author vire
     * @date 2022-09-01 10:51:47
     */
    @ApiModelProperty("干扰类型（存计算结果）基波干扰:enumFIM=0;发射机干扰:enumTIM=1;接收机干扰:enumRIM=2;杂波干扰:enumSIM=3;无干扰:enumABANDON=4;")
    @JsonProperty("jamMarginMode")
    private String jamMarginMode;

    /**
     * dBm（存计算结果）
     *
     * @author vire
     * @date 2022-09-01 10:51:47
     */
    @ApiModelProperty("dBm（存计算结果）")
    @JsonProperty("jamMargin")
    private Double jamMargin;

    /**
     * 路损（存计算结果）
     *
     * @author vire
     * @date 2022-09-01 10:51:47
     */
    @ApiModelProperty("路损（存计算结果）")
    @JsonProperty("pathLoss")
    private Double pathLoss;

    /**
     * 频率带宽修正值（存计算结果）
     *
     * @author vire
     * @date 2022-09-01 10:51:47
     */
    @ApiModelProperty("频率带宽修正值（存计算结果）")
    @JsonProperty("fdr")
    private Double fdr;

    public Double getFrePoint() {
        return frePoint;
    }

    public TransPointMarginVo setFrePoint(Double frePoint) {
        this.frePoint = frePoint;
        return this;
    }

    public Double getPower() {
        return power;
    }

    public TransPointMarginVo setPower(Double power) {
        this.power = power;
        return this;
    }

    public String getJamMarginMode() {
        return jamMarginMode;
    }

    public TransPointMarginVo setJamMarginMode(String jamMarginMode) {
        this.jamMarginMode = jamMarginMode;
        return this;
    }

    public Double getJamMargin() {
        return jamMargin;
    }

    public TransPointMarginVo setJamMargin(Double jamMargin) {
        this.jamMargin = jamMargin;
        return this;
    }

    public Double getPathLoss() {
        return pathLoss;
    }

    public TransPointMarginVo setPathLoss(Double pathLoss) {
        this.pathLoss = pathLoss;
        return this;
    }

    public Double getFdr() {
        return fdr;
    }

    public TransPointMarginVo setFdr(Double fdr) {
        this.fdr = fdr;
        return this;
    }

}