package com.vire.code.base.feign.entity.vo;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.List;

/**
 * @author vire
 * @date 2022/9/27 15:30
 */
public class AreaCalcLineOutVo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 等高线输出数据
     */
    @JsonProperty("arrresult")
    private List<AreaCalcLineVo> areaCalcLine;

    /**
     * 输出图片，需要精选Base64进行解码
     */
    private String imgByteData;

    /**
     * 最大场强值
     */
    private Double maxPower;
    /**
     * 最小场强值
     */
    private Double minPower;
    /**
     * 覆盖率
     */
    private Integer percentage ;
    /**
     * 覆盖能量值
     */
    private String averagePower;

    public List<AreaCalcLineVo> getAreaCalcLine() {
        return areaCalcLine;
    }

    public void setAreaCalcLine(List<AreaCalcLineVo> areaCalcLine) {
        this.areaCalcLine = areaCalcLine;
    }

    public String getImgByteData() {
        return imgByteData;
    }

    public void setImgByteData(String imgByteData) {
        this.imgByteData = imgByteData;
    }

    public Double getMaxPower() {
        return maxPower;
    }

    public void setMaxPower(Double maxPower) {
        this.maxPower = maxPower;
    }

    public Double getMinPower() {
        return minPower;
    }

    public void setMinPower(Double minPower) {
        this.minPower = minPower;
    }

    public Integer getPercentage() {
        return percentage;
    }

    public void setPercentage(Integer percentage) {
        this.percentage = percentage;
    }

    public String getAveragePower() {
        return averagePower;
    }

    public void setAveragePower(String averagePower) {
        this.averagePower = averagePower;
    }
}
