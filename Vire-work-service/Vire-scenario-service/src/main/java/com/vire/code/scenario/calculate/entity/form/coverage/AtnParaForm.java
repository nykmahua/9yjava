package com.vire.code.scenario.calculate.entity.form.coverage;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * 天线参数
 *
 * @author vire
 * @date 2022/7/18 19:06
 */
@ApiModel("天线参数Form")
public class AtnParaForm {

    /**
     * 唯一标识天线名称；用于取天线方向图数据
     */
    @ApiModelProperty("唯一标识天线名称；用于取天线方向图数据")
    private String name;
    /**
     * 天线极化方式+
     * POLAR_H=0;                    	//!< 水平极化
     * POLAR_V=1;                    	//!< 垂直极化
     * POLAR_LHC=2;                    	//!< 左旋圆极化
     * POLAR_RHC=3;                    	//!< 右旋圆极化
     */
    @ApiModelProperty("天线极化方式+\n" +
            "     POLAR_H=0 ： 水平极化\n" +
            "     POLAR_V=1 ： 垂直极化\n" +
            "     POLAR_LHC=2 ：左旋圆极化\n" +
            "     POLAR_RHC=3 ：右旋圆极化")
    private Integer AtnPol;
    /**
     * 天线架设高度
     */
    @ApiModelProperty("天线架设高度")
    private Float AtnHeight;
    /**
     * 天线的调姿角度
     */
    @ApiModelProperty("天线的调姿角度")
    private AltitudeForm AtnAdjustAngle;
    /**
     * 方向图的数据（Azimuth(从0-360), Elevation(从0-180), Value(db值)）  上面的参数是下面文件中的步进
     */
    @ApiModelProperty("方向图的数据（Azimuth(从0-360), Elevation(从0-180), Value(db值)）  上面的参数是下面文件中的步进")
    private List<AntenalDataForm> atnDataMap;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getAtnPol() {
        return AtnPol;
    }

    public void setAtnPol(Integer atnPol) {
        AtnPol = atnPol;
    }

    public float getAtnHeight() {
        return AtnHeight;
    }

    public void setAtnHeight(Float atnHeight) {
        AtnHeight = atnHeight;
    }

    public AltitudeForm getAtnAdjustAngle() {
        return AtnAdjustAngle;
    }

    public void setAtnAdjustAngle(AltitudeForm atnAdjustAngle) {
        AtnAdjustAngle = atnAdjustAngle;
    }

    public List<AntenalDataForm> getAtnDataMap() {
        return atnDataMap;
    }

    public void setAtnDataMap(List<AntenalDataForm> atnDataMap) {
        this.atnDataMap = atnDataMap;
    }
}
