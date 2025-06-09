package com.vire.code.base.feign.entity.vo.matrix.children;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;


/**
 * 频点结构，包括id、频率、功率以及到达功率VO
 *
 * @author vire
 * @date 2022-09-01 11:25:44
 */
@ApiModel("频点结构，包括id、频率、功率以及到达功率VO")
public class TransPointVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 发射机ID
     *
     * @author vire
     * @date 2022-09-01 11:25:44
     */
    @ApiModelProperty("发射机ID")
    @JsonProperty("transId")
    private String transId;

    /**
     * MHz
     *
     * @author vire
     * @date 2022-09-01 11:25:44
     */
    @ApiModelProperty("MHz")
    @JsonProperty("dFre")
    private Double dFre;

    /**
     * dBm
     *
     * @author vire
     * @date 2022-09-01 11:25:44
     */
    @ApiModelProperty("dBm")
    @JsonProperty("dPower")
    private Double dPower;

    /**
     * dBm
     *
     * @author vire
     * @date 2022-09-01 11:25:44
     */
    @ApiModelProperty("dBm")
    @JsonProperty("dArrivedPower")
    private Double dArrivedPower;

    public String getTransId() {
        return transId;
    }

    public TransPointVo setTransId(String transId) {
        this.transId = transId;
        return this;
    }

    public Double getDFre() {
        return dFre;
    }

    public TransPointVo setDFre(Double dFre) {
        this.dFre = dFre;
        return this;
    }

    public Double getDPower() {
        return dPower;
    }

    public TransPointVo setDPower(Double dPower) {
        this.dPower = dPower;
        return this;
    }

    public Double getDArrivedPower() {
        return dArrivedPower;
    }

    public TransPointVo setDArrivedPower(Double dArrivedPower) {
        this.dArrivedPower = dArrivedPower;
        return this;
    }

}