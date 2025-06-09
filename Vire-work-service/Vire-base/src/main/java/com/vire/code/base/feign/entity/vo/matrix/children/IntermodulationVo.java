package com.vire.code.base.feign.entity.vo.matrix.children;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.List;


/**
 * 接收机受到的互调干扰VO
 *
 * @author vire
 * @date 2022-09-01 14:23:42
 */
@ApiModel("接收机受到的互调干扰VO")
public class IntermodulationVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * recvID
     *
     * @author vire
     * @date 2022-09-01 14:23:42
     */
    @ApiModelProperty("recvID")
    @JsonProperty("_recvID")
    private String recvID;

    /**
     * 三阶一型互调
     *
     * @author vire
     * @date 2022-09-01 14:23:42
     */
    @ApiModelProperty("三阶一型互调")
    @JsonProperty("IMJamMarginRecdVec31")
    private List<IMJamMarginRecdVo> imJamMarginRecdVec31;

    /**
     * 三阶二型互调
     *
     * @author vire
     * @date 2022-09-01 14:23:42
     */
    @ApiModelProperty("三阶二型互调")
    @JsonProperty("IMJamMarginRecdVec32")
    private List<IMJamMarginRecdVo> imJamMarginRecdVec32;

    /**
     * 五阶一型互调
     *
     * @author vire
     * @date 2022-09-01 14:23:42
     */
    @ApiModelProperty("五阶一型互调")
    @JsonProperty("IMJamMarginRecdVec51")
    private List<IMJamMarginRecdVo> imJamMarginRecdVec51;

    /**
     * 五阶二型互调
     *
     * @author vire
     * @date 2022-09-01 14:23:42
     */
    @ApiModelProperty("五阶二型互调")
    @JsonProperty("IMJamMarginRecdVec52")
    private List<IMJamMarginRecdVo> imJamMarginRecdVec52;

    public String getRecvID() {
        return recvID;
    }

    public IntermodulationVo setRecvID(String recvID) {
        this.recvID = recvID;
        return this;
    }

    public List<IMJamMarginRecdVo> getImJamMarginRecdVec31() {
        return imJamMarginRecdVec31;
    }

    public IntermodulationVo setImJamMarginRecdVec31(List<IMJamMarginRecdVo> imJamMarginRecdVec31) {
        this.imJamMarginRecdVec31 = imJamMarginRecdVec31;
        return this;
    }

    public List<IMJamMarginRecdVo> getImJamMarginRecdVec32() {
        return imJamMarginRecdVec32;
    }

    public IntermodulationVo setImJamMarginRecdVec32(List<IMJamMarginRecdVo> imJamMarginRecdVec32) {
        this.imJamMarginRecdVec32 = imJamMarginRecdVec32;
        return this;
    }

    public List<IMJamMarginRecdVo> getImJamMarginRecdVec51() {
        return imJamMarginRecdVec51;
    }

    public IntermodulationVo setImJamMarginRecdVec51(List<IMJamMarginRecdVo> imJamMarginRecdVec51) {
        this.imJamMarginRecdVec51 = imJamMarginRecdVec51;
        return this;
    }

    public List<IMJamMarginRecdVo> getImJamMarginRecdVec52() {
        return imJamMarginRecdVec52;
    }

    public IntermodulationVo setImJamMarginRecdVec52(List<IMJamMarginRecdVo> imJamMarginRecdVec52) {
        this.imJamMarginRecdVec52 = imJamMarginRecdVec52;
        return this;
    }

}