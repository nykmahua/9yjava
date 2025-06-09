package com.vire.code.scenario.calculate.entity.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.vire.code.base.feign.entity.vo.PosPointVo;

import java.io.Serializable;

/**
 * @author vire
 * @date 2022/9/27 15:51
 */
public class AreaPointOutVo implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 区域中心位置 经度（度）纬度（度）高（米）
	 */
	@JsonProperty("PostPos")
	private PosPointVo postPos;

	public PosPointVo getPostPos() {
		return postPos;
	}

	public void setPostPos(PosPointVo postPos) {
		this.postPos = postPos;
	}
}
