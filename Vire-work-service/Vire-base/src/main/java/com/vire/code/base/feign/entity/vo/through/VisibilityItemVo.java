package com.vire.code.base.feign.entity.vo.through;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

/**
 * @author vire
 * @date 2022/7/29 12:02
 */
@ApiModel("区域通视计算结果 Vo")
public class VisibilityItemVo implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * 点位置
	 */
	@ApiModelProperty("点位置")
	private PosinfoVo pos;
	/**
	 * 是否可视
	 */
	@ApiModelProperty("是否可视")
	@JsonProperty("bVisiblity")
	private Boolean visiblity;
	/**
	 * 该值是否有效
	 */
	@ApiModelProperty("该值是否有效")
	@JsonProperty("isUseValue")
	private Boolean useValue;

	public PosinfoVo getPos() {
		return pos;
	}

	public void setPos(PosinfoVo pos) {
		this.pos = pos;
	}

	public Boolean getVisiblity() {
		return visiblity;
	}

	public void setVisiblity(Boolean visiblity) {
		this.visiblity = visiblity;
	}

	public Boolean getUseValue() {
		return useValue;
	}

	public void setUseValue(Boolean useValue) {
		this.useValue = useValue;
	}
}
