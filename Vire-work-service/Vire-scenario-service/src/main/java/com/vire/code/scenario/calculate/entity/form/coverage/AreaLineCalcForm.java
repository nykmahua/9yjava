package com.vire.code.scenario.calculate.entity.form.coverage;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 覆盖参数
 *
 * @author vire
 * @date 2022/9/27 16:03
 */
@ApiModel("高程同源 覆盖计算参数Form")
public class AreaLineCalcForm {

    /**
     * 区域计算结构体
     */
    @ApiModelProperty("区域计算结构体")
    private CalcAreaStForm calcAreaSt;

    /**
     * 高程 访问地址
     */
    @ApiModelProperty("高程 访问地址")
    private String url;

    /**
     * 地图数据层数
     */
    @ApiModelProperty("地图数据层数")
    private Integer level;

    public CalcAreaStForm getCalcAreaSt() {
        return calcAreaSt;
    }

    public void setCalcAreaSt(CalcAreaStForm calcAreaSt) {
        this.calcAreaSt = calcAreaSt;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }
}
