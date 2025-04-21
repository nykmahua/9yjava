package com.vire.code.evaluate.entity.dto;

import io.swagger.annotations.ApiModel;

import java.math.BigDecimal;
import java.util.Arrays;

/**
 * <p>
 *
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/17 14:01
 */
@ApiModel("ADC生成权重模型")
public class GenerateWeightAdcDto {
    private int[] nodeIds;
    private BigDecimal[] arrA;
    private BigDecimal[][] matrixD;
    private BigDecimal[] arrC;

    public int[] getNodeIds() {
        return nodeIds;
    }

    public GenerateWeightAdcDto setNodeIds(int[] nodeIds) {
        this.nodeIds = nodeIds;
        return this;
    }

    public BigDecimal[] getArrA() {
        return arrA;
    }

    public GenerateWeightAdcDto setArrA(BigDecimal[] arrA) {
        this.arrA = arrA;
        return this;
    }

    public BigDecimal[][] getMatrixD() {
        return matrixD;
    }

    public GenerateWeightAdcDto setMatrixD(BigDecimal[][] matrixD) {
        this.matrixD = matrixD;
        return this;
    }

    public BigDecimal[] getArrC() {
        return arrC;
    }

    public GenerateWeightAdcDto setArrC(BigDecimal[] arrC) {
        this.arrC = arrC;
        return this;
    }

    @Override
    public String toString() {
        return "GenerateWeightAdcDto{" +
                "nodeIds=" + Arrays.toString(nodeIds) +
                ", arrA=" + Arrays.toString(arrA) +
                ", matrixD=" + Arrays.toString(matrixD) +
                ", arrC=" + Arrays.toString(arrC) +
                '}';
    }
}
