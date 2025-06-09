package com.vire.code.base.feign.entity.vo;

import java.io.Serializable;
import java.util.List;

/**
 * @author vire
 * @date 2022/9/27 15:31
 */
public class AreaCalcLineVo implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 能量值
	 */
	private Double power;

	/**
	 * 能量值对应的线
	 */
	private List<PosPointVo> points;

	public Double getPower() {
		return power;
	}

	public void setPower(Double power) {
		this.power = power;
	}

	public List<PosPointVo> getPoints() {
		return points;
	}

	public void setPoints(List<PosPointVo> points) {
		this.points = points;
	}
}
