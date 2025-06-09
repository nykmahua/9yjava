package com.vire.code.base.feign.entity.vo.link;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

/**
 * 平台经纬高 信息
 *
 * @author vire
 * @date 2022/7/16 15:04
 */
@ApiModel("平台经纬高 信息Vo")
public class LinkPlatVo implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 经纬高
	 */
	@ApiModelProperty("经纬高")
	private PosVo pos;
	/**
	 * 平台ID
	 */
	@ApiModelProperty("平台ID")
	private String strID;
	/**
	 * 类型类型
	 */
	@ApiModelProperty("类型类型")
	private String strPlatType;

	public PosVo getPos() {
		return pos;
	}

	public void setPos(PosVo pos) {
		this.pos = pos;
	}

	public String getStrID() {
		return strID;
	}

	public void setStrID(String strID) {
		this.strID = strID;
	}

	public String getStrPlatType() {
		return strPlatType;
	}

	public void setStrPlatType(String strPlatType) {
		this.strPlatType = strPlatType;
	}
}
