package com.vire.code.base.feign.entity.form.coverage;

import com.vire.code.base.feign.entity.form.area.CircleAreaForm;
import com.vire.code.base.feign.entity.form.area.RectangleAreaForm;
import com.vire.code.base.feign.entity.form.area.SectorAreaForm;

import java.util.List;

/**
 * @author vire
 * @date 2022/7/18 19:26
 */
public class CalcAreaSt {

    /**
     * 辐射源数据，数量>=1
     */
    private List<PlatActor> actorsList;
    /**
     * 区域类型 用于不同的区域取值处理
     * AreaType_RECTANGEL=0;
     * AreaType_CIRCLE=1;
     * AreaType_SECTOR=2;
     */
    private Integer nAreaType;
    /**
     * 矩型区域结构体
     */
    private RectangleAreaForm rectangleArea;
    /**
     * 圆形区域
     */
    private CircleAreaForm circleArea;
    /**
     * 扇形区域
     */
    private SectorAreaForm sectorArea;
    /**
     * 计算类型
     * Cal_MAX=0;                    	//!< 最大值
     * Cal_MIN=1;                    	//!< 最小值
     * Cal_AVG=2;                    	//!< 平均值
     * Cal_SUM=3;                    	//!< 求和
     */
    private Integer cal_type;
    /**
     * 传播模型类型  静态计算用界面选择类型、动态仿真用匹配后的类型的首个
     * PROP_MODEL_ITU368=1;
     * PROP_MODEL_ITUVOACAP=2;
     * PROP_MODEL_ITU525=3;
     * PROP_MODEL_ITU526=4;
     * PROP_MODEL_ITU528=5;
     * PROP_MODEL_ITU533=6;
     * PROP_MODEL_ITU682=7;
     * PROP_MODEL_ITU530=8;
     * PROP_MODEL_ITU618=9;
     * PROP_MODEL_ITU618Tropo=10;
     * PROP_MODEL_ITU676=11;
     * PROP_MODEL_ITU680=12;
     * PROP_MODEL_ITU684=13;
     * PROP_MODEL_ITU837=14;
     * PROP_MODEL_ITU838=15;                    	//!< 雨衰模型
     * PROP_MODEL_ITU839=16;
     * PROP_MODEL_ITU840=17;                    	//!< 环境传播
     * PROP_MODEL_ITU1147=18;
     * PROP_MODEL_ITU1546=19;
     * PROP_MODEL_ITU2041=20;
     * PROP_MODEL_ITM=21;
     * PROP_MODEL_GBT14617=22;
     * PROP_MODEL_Cost231Hata=23;
     * PROP_MODEL_Cost231WI=24;
     * PROP_MODEL_Seaface=25;
     * PROP_MODEL_CCIR=26;
     * PROP_MODEL_Carey=27;
     * PROP_MODEL_LEE=28;
     * PROP_MODEL_WaveGuide=29;
     * PROP_MODEL_OkumuHata=30;
     * PROP_MODEL_ITU620=31;
     * PROP_MODEL_ITU681=32;
     * PROP_MODEL_ITU435=33;
     * PROP_MODEL_ITU452=34;
     * PROP_MODEL_ITU1238=35;
     * PROP_MODEL_ParabolicEquation=36;
     * PROP_MODEL_END=37;
     */
    private Integer propType;

    /**
     * 前端输入,小于该值的场强过滤掉
     */
    private Double powerLimit;

    private Integer line_number;

    private TerrainInfo terrainInfo;

    public List<PlatActor> getActorsList() {
        return actorsList;
    }

    public void setActorsList(List<PlatActor> actorsList) {
        this.actorsList = actorsList;
    }

    public Integer getnAreaType() {
        return nAreaType;
    }

    public void setnAreaType(Integer nAreaType) {
        this.nAreaType = nAreaType;
    }

    public RectangleAreaForm getRectangleArea() {
        return rectangleArea;
    }

    public void setRectangleArea(RectangleAreaForm rectangleArea) {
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

    public Integer getCal_type() {
        return cal_type;
    }

    public void setCal_type(Integer cal_type) {
        this.cal_type = cal_type;
    }

    public Integer getPropType() {
        return propType;
    }

    public void setPropType(Integer propType) {
        this.propType = propType;
    }

    public Double getPowerLimit() {
        return powerLimit;
    }

    public void setPowerLimit(Double powerLimit) {
        this.powerLimit = powerLimit;
    }

    public Integer getLine_number() {
        return line_number;
    }

    public void setLine_number(Integer line_number) {
        this.line_number = line_number;
    }

    public TerrainInfo getTerrainInfo() {
        return terrainInfo;
    }

    public void setTerrainInfo(TerrainInfo terrainInfo) {
        this.terrainInfo = terrainInfo;
    }
}
