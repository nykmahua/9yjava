package com.vire.code.base.feign.entity.vo;

import com.vire.code.base.feign.entity.form.coverage.PosPoint;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * @author liaojc
 * @date 2024/5/20 17:11
 */
public class CommunAreaOutputVo {

    @ApiModelProperty("最大通信距离Km")
    private double maxCommunDis;
    @ApiModelProperty("行")
    private int row;
    @ApiModelProperty("列")
    private int col;
    @ApiModelProperty("计算结果数据流Base64格式")
    private String resultBase64;

    @ApiModelProperty("计算输出结果")

    private List<PointCalcResult> radius;
    @ApiModelProperty("左上角点位置")
    private PosPoint leftpos;

    @ApiModelProperty("右下角点位置")
    private PosPoint rightpos;

    public double getMaxCommunDis() {
        return maxCommunDis;
    }

    public void setMaxCommunDis(double maxCommunDis) {
        this.maxCommunDis = maxCommunDis;
    }

    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public int getCol() {
        return col;
    }

    public void setCol(int col) {
        this.col = col;
    }

    public String getResultBase64() {
        return resultBase64;
    }

    public void setResultBase64(String resultBase64) {
        this.resultBase64 = resultBase64;
    }

    public List<PointCalcResult> getRadius() {
        return radius;
    }

    public void setRadius(List<PointCalcResult> radius) {
        this.radius = radius;
    }

    public PosPoint getLeftpos() {
        return leftpos;
    }

    public void setLeftpos(PosPoint leftpos) {
        this.leftpos = leftpos;
    }

    public PosPoint getRightpos() {
        return rightpos;
    }

    public void setRightpos(PosPoint rightpos) {
        this.rightpos = rightpos;
    }
}
