package com.vire.code.base.feign.entity.vo.through;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.List;

/**
 * @author vire
 * @date 2022/7/29 11:58
 */
@ApiModel("计算结果Vo")
public class ThroughCalVo implements Serializable {

	private static final long serialVersionUID = 1L;

	@ApiModelProperty("计算结果")
	@JsonProperty("Result")
	private List<VisibilityResultVo> resultVos;

	public List<VisibilityResultVo> getResultVos() {
		return resultVos;
	}

	public void setResultVos(List<VisibilityResultVo> resultVos) {
		this.resultVos = resultVos;
	}
}
