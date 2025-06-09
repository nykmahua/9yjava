package com.vire.code.base.feign.entity.form;



import com.vire.code.base.feign.entity.form.area.CircleAreaForm;
import com.vire.code.base.feign.entity.form.area.SectorAreaForm;
import com.vire.code.base.feign.entity.form.coverage.area.RectangleArea;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * @author wuql
 * @description:
 * @date 2023/11/9 9:28
 */
@ApiModel("通视计算输入")
public class VisibilityCalcTypeInput {

	@ApiModelProperty("计算类型[0](点到点)、[1](点到轨迹)、[2](点到区域)")
	private Integer calcType;

	@ApiModelProperty("计算点集[目标位置]")
	private List<PosPoint> calcPoints;

	@ApiModelProperty("平台位置[源位置]")
	private PosPoint actorPos;

	@ApiModelProperty("计算区域类型[0]矩形、[1]圆形、[2]扇形")
	private Integer areaCat;

	@ApiModelProperty("矩型区域结构体")
	private RectangleArea rectangleArea;

	@ApiModelProperty("圆形区域")
	private CircleAreaForm circleArea;

	@ApiModelProperty("扇形区域")
	private SectorAreaForm sectorArea;

	@ApiModelProperty("区域高程数据")
	private Terrain terrainInfo;

	@ApiModelProperty("通视计算的高度集合[至少一个]")
	private List<Double> arrHeight;

	public Integer getCalcType() {
		return calcType;
	}

	public void setCalcType(Integer calcType) {
		this.calcType = calcType;
	}

	public List<PosPoint> getCalcPoints() {
		return calcPoints;
	}

	public void setCalcPoints(List<PosPoint> calcPoints) {
		this.calcPoints = calcPoints;
	}

	public PosPoint getActorPos() {
		return actorPos;
	}

	public void setActorPos(PosPoint actorPos) {
		this.actorPos = actorPos;
	}

	public Integer getAreaCat() {
		return areaCat;
	}

	public void setAreaCat(Integer areaCat) {
		this.areaCat = areaCat;
	}

	public RectangleArea getRectangleArea() {
		return rectangleArea;
	}

	public void setRectangleArea(RectangleArea rectangleArea) {
		this.rectangleArea = rectangleArea;
	}

	public CircleAreaForm getCircleArea() {
		return circleArea;
	}

	public void setCircleArea(CircleAreaForm circleArea) {
		this.circleArea = circleArea;
	}

	public SectorAreaForm getSectorArea() {
		return sectorArea;
	}

	public void setSectorArea(SectorAreaForm sectorArea) {
		this.sectorArea = sectorArea;
	}

	public Terrain getTerrainInfo() {
		return terrainInfo;
	}

	public void setTerrainInfo(Terrain terrainInfo) {
		this.terrainInfo = terrainInfo;
	}

	public List<Double> getArrHeight() {
		return arrHeight;
	}

	public void setArrHeight(List<Double> arrHeight) {
		this.arrHeight = arrHeight;
	}
}
