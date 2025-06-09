package com.vire.code.base.feign.entity.form.link;

/** 链路配置 信息
 * @author vire
 * @date 2022/7/16 15:03
 */
public class CalcParam {
    /**
     * 频率
     */
    private Double freq;
    /**
     * 带宽
     */
    private Double bandwidth;
    /**
     * 发射功率
     */
    private Double sendPower;
    /**
     * 发射天线增益
     */
    private Double tranAtnGain;
    /**
     * 接收天线增益
     */
    private Double recvAtnGain;
    /**
     * 传播模型
     */
    private Double nModelType;

    public Double getFreq() {
        return freq;
    }

    public void setFreq(Double freq) {
        this.freq = freq;
    }

    public Double getBandwidth() {
        return bandwidth;
    }

    public void setBandwidth(Double bandwidth) {
        this.bandwidth = bandwidth;
    }

    public Double getSendPower() {
        return sendPower;
    }

    public void setSendPower(Double sendPower) {
        this.sendPower = sendPower;
    }

    public Double getTranAtnGain() {
        return tranAtnGain;
    }

    public void setTranAtnGain(Double tranAtnGain) {
        this.tranAtnGain = tranAtnGain;
    }

    public Double getRecvAtnGain() {
        return recvAtnGain;
    }

    public void setRecvAtnGain(Double recvAtnGain) {
        this.recvAtnGain = recvAtnGain;
    }

    public Double getnModelType() {
        return nModelType;
    }

    public void setnModelType(Double nModelType) {
        this.nModelType = nModelType;
    }
}
