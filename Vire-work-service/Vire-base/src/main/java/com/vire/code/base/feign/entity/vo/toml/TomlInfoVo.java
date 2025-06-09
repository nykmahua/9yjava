package com.vire.code.base.feign.entity.vo.toml;

import java.io.Serializable;

/**
 * @author vire
 * @date 2022/7/15 21:06
 */
public class TomlInfoVo implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * 传播模型名称
	 */
	private String name;
	/**
	 * 描述
	 */
	private String des;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDes() {
		return des;
	}

	public void setDes(String des) {
		this.des = des;
	}

}
