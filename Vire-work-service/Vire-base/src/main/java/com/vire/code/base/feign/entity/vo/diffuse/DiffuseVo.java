package com.vire.code.base.feign.entity.vo.diffuse;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.List;

/**
 * @author vire
 * @date 2022/8/11 10:43
 */
@ApiModel("传播模型列表信息Vo")
public class DiffuseVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 传播模型列表
     */
    @ApiModelProperty("传播模型列表")
    private List<String> result;

    /**
     * 所有传播模型额外设置参数【自行解析】
     */
    @ApiModelProperty("所有传播模型额外设置参数【自行解析】")
    private String propParamsJson;

    public String getPropParamsJson() {
        return propParamsJson;
    }

    public void setPropParamsJson(String propParamsJson) {
        this.propParamsJson = propParamsJson;
    }

    public List<String> getResult() {
        return result;
    }

    public void setResult(List<String> result) {
        this.result = result;
    }
}
