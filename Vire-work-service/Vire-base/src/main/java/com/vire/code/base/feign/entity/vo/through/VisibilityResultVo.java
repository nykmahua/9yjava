package com.vire.code.base.feign.entity.vo.through;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.List;

/**
 * @author vire
 * @date 2022/7/29 12:00
 */
@ApiModel("计算结果集合 Vo")
public class VisibilityResultVo implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 通视计算高度
	 */
	@ApiModelProperty("通视计算高度")
	@JsonProperty("Height")
	private Double height;
	/**
	 * 行
	 */
	@ApiModelProperty("行")
	@JsonProperty("Row")
	private Integer row;
	/**
	 * 列
	 */
	@ApiModelProperty("列")
	@JsonProperty("Col")
	private Integer col;
	/**
	 * 输出结果
	 */
	@ApiModelProperty("输出结果")
	private List<VisibilityItemVo> arrResult;
	/**
	 * 最大计算半径
	 */
	@ApiModelProperty("最大计算半径")
	private Double maxRaduis;

	public Double getMaxRaduis() {
		return maxRaduis;
	}

	public void setMaxRaduis(Double maxRaduis) {
		this.maxRaduis = maxRaduis;
	}

	public Double getHeight() {
		return height;
	}

	public void setHeight(Double height) {
		this.height = height;
	}

	public Integer getRow() {
		return row;
	}

	public void setRow(Integer row) {
		this.row = row;
	}

	public Integer getCol() {
		return col;
	}

	public void setCol(Integer col) {
		this.col = col;
	}

	public List<VisibilityItemVo> getArrResult() {
		return arrResult;
	}

	public void setArrResult(List<VisibilityItemVo> arrResult) {
		this.arrResult = arrResult;
	}
}
