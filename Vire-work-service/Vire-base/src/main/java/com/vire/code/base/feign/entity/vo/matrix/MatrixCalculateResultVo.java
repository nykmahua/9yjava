package com.vire.code.base.feign.entity.vo.matrix;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.vire.code.base.feign.entity.vo.matrix.children.IntermodulationVo;
import com.vire.code.base.feign.entity.vo.matrix.children.MarginResultVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.List;


/**
 * 四级预测接口计算结果VO
 *
 * @author vire
 * @date 2022-09-01 10:30:05
 */
@ApiModel("四级预测接口计算结果VO")
public class MatrixCalculateResultVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 受到的干扰及其它信息
     *
     * @author vire
     * @date 2022-09-01 10:30:05
     */
    @ApiModelProperty("受到的干扰及其它信息")
    @JsonProperty("MarginResults")
    private List<MarginResultVo> marginResults;

    /**
     * 受到的互调干扰，会产生建议修改频率，主要用于建议
     *
     * @author vire
     * @date 2022-09-01 10:30:05
     */
    @ApiModelProperty("受到的互调干扰，会产生建议修改频率，主要用于建议")
    @JsonProperty("Intermodulations")
    private List<IntermodulationVo> intermodulations;

    public List<MarginResultVo> getMarginResults() {
        return marginResults;
    }

    public MatrixCalculateResultVo setMarginResults(List<MarginResultVo> marginResults) {
        this.marginResults = marginResults;
        return this;
    }

    public List<IntermodulationVo> getIntermodulations() {
        return intermodulations;
    }

    public MatrixCalculateResultVo setIntermodulations(List<IntermodulationVo> intermodulations) {
        this.intermodulations = intermodulations;
        return this;
    }

}