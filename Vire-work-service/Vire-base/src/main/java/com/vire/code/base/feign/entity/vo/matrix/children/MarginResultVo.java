package com.vire.code.base.feign.entity.vo.matrix.children;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;


/**
 * 受到的干扰及其它信息VO
 *
 * @author vire
 * @date 2022-09-01 10:37:19
 */
@ApiModel("受到的干扰及其它信息VO")
public class MarginResultVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 受到的干扰及其它信息
     *
     * @author vire
     * @date 2022-09-01 10:37:19
     */
    @ApiModelProperty("受到的干扰及其它信息")
    @JsonProperty("MaxMargin")
    private Double maxMargin;

    /**
     * 地表距离km
     *
     * @author vire
     * @date 2022-09-01 10:37:19
     */
    @ApiModelProperty("地表距离km")
    @JsonProperty("R0")
    private Double r0;

    /**
     * 地表通视距离km
     *
     * @author vire
     * @date 2022-09-01 10:37:19
     */
    @ApiModelProperty("地表通视距离km")
    @JsonProperty("R1")
    private Double r1;

    /**
     * 接收机频率
     *
     * @author vire
     * @date 2022-09-01 10:37:19
     */
    @ApiModelProperty("接收机频率")
    @JsonProperty("RecvFrequency")
    private Double recvFrequency;

    /**
     * 发射机天线增益
     *
     * @author vire
     * @date 2022-09-01 10:37:19
     */
    @ApiModelProperty("发射机天线增益")
    @JsonProperty("TransGain")
    private Double transGain;

    /**
     * 接收机天线增益
     *
     * @author vire
     * @date 2022-09-01 10:37:19
     */
    @ApiModelProperty("接收机天线增益")
    @JsonProperty("RecvGain")
    private Double recvGain;

    /**
     * 极化修正
     *
     * @author vire
     * @date 2022-09-01 10:37:19
     */
    @ApiModelProperty("极化修正")
    @JsonProperty("Lpo")
    private Double lpo;

    /**
     * 发射机ID
     *
     * @author vire
     * @date 2022-09-01 10:37:19
     */
    @ApiModelProperty("发射机ID")
    @JsonProperty("RecvID")
    private String recvID;

    /**
     * 接收机ID
     *
     * @author vire
     * @date 2022-09-01 10:37:19
     */
    @ApiModelProperty("接收机ID")
    @JsonProperty("TransID")
    private String transID;

    /**
     * 基波谐波杂波
     *
     * @author vire
     * @date 2022-09-01 10:37:19
     */
    @ApiModelProperty("基波谐波杂波")
    @JsonProperty("HarmonicClutter")
    private HarmonicClutterVo harmonicClutter;

    public Double getMaxMargin() {
        return maxMargin;
    }

    public MarginResultVo setMaxMargin(Double maxMargin) {
        this.maxMargin = maxMargin;
        return this;
    }

    public Double getR0() {
        return r0;
    }

    public MarginResultVo setR0(Double r0) {
        this.r0 = r0;
        return this;
    }

    public Double getR1() {
        return r1;
    }

    public MarginResultVo setR1(Double r1) {
        this.r1 = r1;
        return this;
    }

    public Double getRecvFrequency() {
        return recvFrequency;
    }

    public MarginResultVo setRecvFrequency(Double recvFrequency) {
        this.recvFrequency = recvFrequency;
        return this;
    }

    public Double getTransGain() {
        return transGain;
    }

    public MarginResultVo setTransGain(Double transGain) {
        this.transGain = transGain;
        return this;
    }

    public Double getRecvGain() {
        return recvGain;
    }

    public MarginResultVo setRecvGain(Double recvGain) {
        this.recvGain = recvGain;
        return this;
    }

    public Double getLpo() {
        return lpo;
    }

    public MarginResultVo setLpo(Double lpo) {
        this.lpo = lpo;
        return this;
    }

    public String getRecvID() {
        return recvID;
    }

    public MarginResultVo setRecvID(String recvID) {
        this.recvID = recvID;
        return this;
    }

    public String getTransID() {
        return transID;
    }

    public MarginResultVo setTransID(String transID) {
        this.transID = transID;
        return this;
    }

    public HarmonicClutterVo getHarmonicClutter() {
        return harmonicClutter;
    }

    public MarginResultVo setHarmonicClutter(HarmonicClutterVo harmonicClutter) {
        this.harmonicClutter = harmonicClutter;
        return this;
    }

}