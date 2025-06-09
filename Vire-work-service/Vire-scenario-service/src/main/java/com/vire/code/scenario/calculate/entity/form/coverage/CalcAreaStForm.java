package com.vire.code.scenario.calculate.entity.form.coverage;


import com.vire.code.scenario.calculate.entity.form.coverage.area.CircleAreaForm;
import com.vire.code.scenario.calculate.entity.form.coverage.area.RectangleAreaForm;
import com.vire.code.scenario.calculate.entity.form.coverage.area.SectorAreaForm;
import com.vire.code.scenario.calculate.entity.form.point.AreaPointStForm;
import com.vire.code.base.feign.entity.form.coverage.AtnAdjustAngle;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 覆盖范围分析 Data
 *
 * @author vire
 * @date 2022/7/18 19:26
 */
@ApiModel("覆盖范围分析 Form")
public class CalcAreaStForm {


    /**
     * 区域采集中心点
     */
    @ApiModelProperty("区域采集中心点")
    private AreaPointStForm areaPointSt;

    /**
     * 辐射源数据，数量>=1
     */
    @ApiModelProperty("辐射源数据")
    private PlatActorForm platActor;
    /**
     * 区域类型 用于不同的区域取值处理
     * AreaType_RECTANGEL=0;
     * AreaType_CIRCLE=1;
     * AreaType_SECTOR=2;
     */
    @ApiModelProperty("区域类型 用于不同的区域取值处理AreaType_RECTANGEL=0;AreaType_CIRCLE=1;AreaType_SECTOR=2;")
    private Integer nAreaType;
    /**
     * 矩型区域结构体
     */
    @ApiModelProperty("矩型区域结构体")
    private RectangleAreaForm rectangleArea;
    /**
     * 圆形区域
     */
    @ApiModelProperty("圆形区域")
    private CircleAreaForm circleArea;
    /**
     * 扇形区域
     */
    @ApiModelProperty("扇形区域")
    private SectorAreaForm sectorArea;

    /**
     * 传播模型类型  静态计算用界面选择类型、动态仿真用匹配后的类型的首个
     * 3:ITU-P.525:'ITU525模型，对于点对点链路，计算全向天线间的自由空间衰减，即自由空间基本传输损耗,电波在自由空间传播时，其能量既不会被障碍物所吸收，也不会产生散射或反射。一般认为只要地面上空的大气层是各向同性的均匀媒介，其相对介电导数和相对导磁率都是1，传播路径上没有障碍物阻挡，到达接收天线的地面反射信号场强也可以忽略不计，在这样的情况下，电波的传播方式都被认为是在自由空间传播'
     * 8:ITU-P.530:'ITU-P.530模型算法适用于地面视距路径，最远距离小于200Km，适用频段为150MHz-40GHz'
     * 9:ITU-P.618:'ITU_R P.618模型算法适用于卫星和地面站之间固定业务的传播损耗,考虑自由空间、大气衰减、雨衰、云衰、对流层闪烁和多路径损耗、电离层闪烁这6种模型造成的损耗'
     * 12:ITU-P.680:'ITU-R P.680模型用于预测地球与空间海事移动通信系统路径损耗,适用范围频率0.8-8GHz,仰角范围是5~20°'
     * 20:ITU-P.2041:'ITU_R P.2041模型算法适用于计算机载平台和空间以及机载平台和地面之间的链路，且频率在55GHz之下的传播损耗,这些预测方法适用于机载平台和空间以及机载平台和地面之间的链路，其中：频率 <= 55 GHz；局部水平面仰角 (φ) >= 5°'
     * 25:Seaface:'海面传播模型算法用于地面业务的点到面预测，频率范围在30~3000MHz，可用于陆地链路、海面链路及陆海混合链路，收发天线间的距离在1~1000Km，有效发射天线高度不高于3000m'
     * 32:ITU-P.681:'ITU_R P.681模型算法适用于同步卫星和地面站之间移动业务的传播损耗,只考虑了路边植被遮蔽损耗，范围在800 MHz 至20 GHz、路径仰角在7°至60°以及遍历路程在1% 至80%范围内'
     * 31:ITM:'ITU_R P.452模型算法用于估计在频率从大约0.1 至50 GHz时地球表面上电台之间微波干扰的一种预测方法，该方法考虑了晴空和水汽凝结物散射干扰两种机制'
     * 34::ITU-P.452:'ITU_R P.452模型算法用于估计在频率从大约0.1 至50 GHz时地球表面上电台之间微波干扰的一种预测方法，该方法考虑了晴空和水汽凝结物散射干扰两种机制'
     */
    @ApiModelProperty("传播模型类型    " +
            "    3:ITU-P.525:'ITU525模型，对于点对点链路，计算全向天线间的自由空间衰减，即自由空间基本传输损耗,电波在自由空间传播时，其能量既不会被障碍物所吸收，也不会产生散射或反射。一般认为只要地面上空的大气层是各向同性的均匀媒介，其相对介电导数和相对导磁率都是1，传播路径上没有障碍物阻挡，到达接收天线的地面反射信号场强也可以忽略不计，在这样的情况下，电波的传播方式都被认为是在自由空间传播'\n" +
            "    8:ITU-P.530:'ITU-P.530模型算法适用于地面视距路径，最远距离小于200Km，适用频段为150MHz-40GHz'\n" +
            "    9:ITU-P.618:'ITU_R P.618模型算法适用于卫星和地面站之间固定业务的传播损耗,考虑自由空间、大气衰减、雨衰、云衰、对流层闪烁和多路径损耗、电离层闪烁这6种模型造成的损耗'\n" +
            "    12:ITU-P.680:'ITU-R P.680模型用于预测地球与空间海事移动通信系统路径损耗,适用范围频率0.8-8GHz,仰角范围是5~20°'\n" +
            "    20:ITU-P.2041:'ITU_R P.2041模型算法适用于计算机载平台和空间以及机载平台和地面之间的链路，且频率在55GHz之下的传播损耗,这些预测方法适用于机载平台和空间以及机载平台和地面之间的链路，其中：频率 <= 55 GHz；局部水平面仰角 (φ) >= 5°'\n" +
            "    25:Seaface:'海面传播模型算法用于地面业务的点到面预测，频率范围在30~3000MHz，可用于陆地链路、海面链路及陆海混合链路，收发天线间的距离在1~1000Km，有效发射天线高度不高于3000m'\n" +
            "    32:ITU-P.681:'ITU_R P.681模型算法适用于同步卫星和地面站之间移动业务的传播损耗,只考虑了路边植被遮蔽损耗，范围在800 MHz 至20 GHz、路径仰角在7°至60°以及遍历路程在1% 至80%范围内'\n" +
            "    31:ITM:'ITU_R P.452模型算法用于估计在频率从大约0.1 至50 GHz时地球表面上电台之间微波干扰的一种预测方法，该方法考虑了晴空和水汽凝结物散射干扰两种机制'\n" +
            "    34::ITU-P.452:'ITU_R P.452模型算法用于估计在频率从大约0.1 至50 GHz时地球表面上电台之间微波干扰的一种预测方法，该方法考虑了晴空和水汽凝结物散射干扰两种机制'")
    private Integer propType;

    /**
     * 前端输入,小于该值的场强过滤掉
     */
    @ApiModelProperty("前端输入,小于该值的场强过滤掉")
    private Double powerLimit;

    private Integer propVisibility;

    private AtnAdjustAngle atnAdjustAngle;

    public PlatActorForm getPlatActor() {
        return platActor;
    }

    public void setPlatActor(PlatActorForm platActor) {
        this.platActor = platActor;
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

    public Integer getPropType() {
        return propType;
    }

    public void setPropType(Integer propType) {
        this.propType = propType;
    }

    public AreaPointStForm getAreaPointSt() {
        return areaPointSt;
    }

    public void setAreaPointSt(AreaPointStForm areaPointSt) {
        this.areaPointSt = areaPointSt;
    }

    public Double getPowerLimit() {
        return powerLimit;
    }

    public void setPowerLimit(Double powerLimit) {
        this.powerLimit = powerLimit;
    }

    public Integer getPropVisibility() {
        return propVisibility;
    }

    public void setPropVisibility(Integer propVisibility) {
        this.propVisibility = propVisibility;
    }

    public AtnAdjustAngle getAtnAdjustAngle() {
        return atnAdjustAngle;
    }

    public void setAtnAdjustAngle(AtnAdjustAngle atnAdjustAngle) {
        this.atnAdjustAngle = atnAdjustAngle;
    }
}
