package com.vire.code.base.feign.entity.vo.toml;

import java.io.Serializable;
import java.util.List;

/**
 * 所有传播模型名称及描述Vo
 *
 * @author vire
 * @date 2022/7/15 20:28
 */
public class TomlDataVo implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 所有传播模型名称及描述
	 */
	private List<TomlInfoVo> arrTomldata;

	public List<TomlInfoVo> getArrTomldata() {
		return arrTomldata;
	}

	public void setArrTomldata(List<TomlInfoVo> arrTomldata) {
		this.arrTomldata = arrTomldata;
	}

}
