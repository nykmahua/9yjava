package com.vire.code.base.feign.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * @author wuql
 * @description:
 * @date 2023/11/9 9:44
 */
@ApiModel("区域高程信息")
public class TerrainAltData {
	@ApiModelProperty("起始经度")
	private Double start_lon;

	@ApiModelProperty("起始纬度")
	private Double start_lat;

	@ApiModelProperty("结束经度")
	private Double end_lon;

	@ApiModelProperty("结束经度")
	private Double end_lat;

	@ApiModelProperty("高层数据的行数")
	private Integer nRow;

	@ApiModelProperty("高层数据的列数")
	private Integer nCol;

	@ApiModelProperty("采样精度")
	private Double dPrecision;

	@ApiModelProperty("区域的高层数据")
	private List<Double> ElevationData;

	public Double getStart_lon() {
		return start_lon;
	}

	public void setStart_lon(Double start_lon) {
		this.start_lon = start_lon;
	}

	public Double getStart_lat() {
		return start_lat;
	}

	public void setStart_lat(Double start_lat) {
		this.start_lat = start_lat;
	}

	public Double getEnd_lon() {
		return end_lon;
	}

	public void setEnd_lon(Double end_lon) {
		this.end_lon = end_lon;
	}

	public Double getEnd_lat() {
		return end_lat;
	}

	public void setEnd_lat(Double end_lat) {
		this.end_lat = end_lat;
	}

	public Integer getnRow() {
		return nRow;
	}

	public void setnRow(Integer nRow) {
		this.nRow = nRow;
	}

	public Integer getnCol() {
		return nCol;
	}

	public void setnCol(Integer nCol) {
		this.nCol = nCol;
	}

	public Double getdPrecision() {
		return dPrecision;
	}

	public void setdPrecision(Double dPrecision) {
		this.dPrecision = dPrecision;
	}

	public List<Double> getElevationData() {
		return ElevationData;
	}

	public void setElevationData(List<Double> elevationData) {
		ElevationData = elevationData;
	}
}
