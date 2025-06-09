package com.vire.code.base.feign.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * @author wuql
 * @description:
 * @date 2023/11/9 9:28
 */
@ApiModel("包络通视计算输入")
public class VisibilityCalcByAngleInput {

	@ApiModelProperty("兵力所在位置")
	private PosPoint posActor;

	@ApiModelProperty("计算半径[Km]")
	private double calRadius;

	@ApiModelProperty("角度间隔 [°]")
	private double angle_interval;

	@ApiModelProperty("起始计算角度[° 0~360]")
	private double start_angle;

	@ApiModelProperty("终止计算角度[° 0~360]")
	private double end_angle;

	@ApiModelProperty("区域高程数据")
	private TerrainAltData terrainData;

	@ApiModelProperty("高度类型")
	private int htType;

	@ApiModelProperty("通视计算的高度集合[至少一个]")
	private List<Double> arrHeight;

	@ApiModelProperty("是否自适应，[true]:如果计算点数超过预设值8*1e6将自动降低精度，[false]:使用输入精度计算")
	private boolean isauto;

	@ApiModelProperty("是否投影到计算层")
	private boolean isProjection;

	public PosPoint getPosActor() {
		return posActor;
	}

	public void setPosActor(PosPoint posActor) {
		this.posActor = posActor;
	}

	public double getCalRadius() {
		return calRadius;
	}

	public void setCalRadius(double calRadius) {
		this.calRadius = calRadius;
	}

	public double getAngle_interval() {
		return angle_interval;
	}

	public void setAngle_interval(double angle_interval) {
		this.angle_interval = angle_interval;
	}

	public double getStart_angle() {
		return start_angle;
	}

	public void setStart_angle(double start_angle) {
		this.start_angle = start_angle;
	}

	public double getEnd_angle() {
		return end_angle;
	}

	public void setEnd_angle(double end_angle) {
		this.end_angle = end_angle;
	}

	public TerrainAltData getTerrainData() {
		return terrainData;
	}

	public void setTerrainData(TerrainAltData terrainData) {
		this.terrainData = terrainData;
	}

	public int getHtType() {
		return htType;
	}

	public void setHtType(int htType) {
		this.htType = htType;
	}

	public List<Double> getArrHeight() {
		return arrHeight;
	}

	public void setArrHeight(List<Double> arrHeight) {
		this.arrHeight = arrHeight;
	}

	public boolean getIsauto() {
		return isauto;
	}

	public void setIsauto(boolean isauto) {
		this.isauto = isauto;
	}

	public boolean getIsProjection() {
		return isProjection;
	}

	public void setIsProjection(boolean projection) {
		isProjection = projection;
	}
}
