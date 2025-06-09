package com.vire.code.base.feign.entity.vo;

import java.io.Serializable;
import java.util.List;

/**
 * @author vire
 * @date 2022/7/18 19:36
 */
public class AreaCalcOutVo implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * 区域计算输出结果
	 */
	private List<PointCalcResultVo> arrValues;

	public List<PointCalcResultVo> getArrValues() {
		return arrValues;
	}

	public void setArrValues(List<PointCalcResultVo> arrValues) {
		this.arrValues = arrValues;
	}
}
