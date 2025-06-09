package com.vire.code.base.feign.entity.vo.link;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

/**
 * 链路计算结果
 *
 * @author vire
 * @date 2022/7/16 15:50
 */
@ApiModel("链路计算结果 集合Vo")
public class LinkCalcOutResultVo implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * 发射平台
	 */
	@ApiModelProperty("发射平台")
	private LinkPlatVo srcPlat;
	/**
	 * 接收平台
	 */
	@ApiModelProperty("接收平台")
	private LinkPlatVo dstPlat;

	@ApiModelProperty("链路计算结果")
	private LinkCalcOutVo objLinkCalcOut;

	public LinkPlatVo getSrcPlat() {
		return srcPlat;
	}

	public void setSrcPlat(LinkPlatVo srcPlat) {
		this.srcPlat = srcPlat;
	}

	public LinkPlatVo getDstPlat() {
		return dstPlat;
	}

	public void setDstPlat(LinkPlatVo dstPlat) {
		this.dstPlat = dstPlat;
	}

	public LinkCalcOutVo getObjLinkCalcOut() {
		return objLinkCalcOut;
	}

	public void setObjLinkCalcOut(LinkCalcOutVo objLinkCalcOut) {
		this.objLinkCalcOut = objLinkCalcOut;
	}
}
