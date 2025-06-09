package com.vire.code.base.feign.entity.vo;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

/**
 * @author vire
 * @date 2022/8/30 11:12
 */
public class PostPosVo implements Serializable {
	private static final long serialVersionUID = 1L;

	@JsonProperty("PostPos")
	private PosPointVo posPointVo;

	public PosPointVo getPosPointVo() {
		return posPointVo;
	}

	public void setPosPointVo(PosPointVo posPointVo) {
		this.posPointVo = posPointVo;
	}
}
