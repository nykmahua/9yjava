package com.vire.code.base.feign.entity.vo.matrix.children;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.List;


/**
 * 基波谐波杂波VO
 *
 * @author vire
 * @date 2022-09-01 10:40:33
 */
@ApiModel("基波谐波杂波VO")
public class HarmonicClutterVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 基波干扰余量
     *
     * @author vire
     * @date 2022-09-01 10:40:33
     */
    @ApiModelProperty("基波干扰余量")
    @JsonProperty("BaseMargin")
    private TransPointMarginVo baseMargin;

    /**
     * 谐波干扰余量
     *
     * @author vire
     * @date 2022-09-01 10:40:33
     */
    @ApiModelProperty("谐波干扰余量")
    @JsonProperty("harmonicMargins")
    private List<TransPointMarginVo> harmonicMargins;

    /**
     * 杂波干扰余量
     *
     * @author vire
     * @date 2022-09-01 10:40:33
     */
    @ApiModelProperty("杂波干扰余量")
    @JsonProperty("strayMargins")
    private List<TransPointMarginVo> strayMargins;

    public TransPointMarginVo getBaseMargin() {
        return baseMargin;
    }

    public void setBaseMargin(TransPointMarginVo baseMargin) {
        this.baseMargin = baseMargin;
    }

    public List<TransPointMarginVo> getHarmonicMargins() {
        return harmonicMargins;
    }

    public void setHarmonicMargins(List<TransPointMarginVo> harmonicMargins) {
        this.harmonicMargins = harmonicMargins;
    }

    public List<TransPointMarginVo> getStrayMargins() {
        return strayMargins;
    }

    public void setStrayMargins(List<TransPointMarginVo> strayMargins) {
        this.strayMargins = strayMargins;
    }
}