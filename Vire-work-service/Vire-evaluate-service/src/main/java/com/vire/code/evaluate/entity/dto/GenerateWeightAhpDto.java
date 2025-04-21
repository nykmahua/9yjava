package com.vire.code.evaluate.entity.dto;

import io.swagger.annotations.ApiModel;

import java.util.Arrays;

/**
 * <p>
 *
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/17 14:01
 */
@ApiModel("AHP生成权重模型")
public class GenerateWeightAhpDto {
    private int[] nodeIds;
    private String[][] matrix;

    public int[] getNodeIds() {
        return nodeIds;
    }

    public GenerateWeightAhpDto setNodeIds(int[] nodeIds) {
        this.nodeIds = nodeIds;
        return this;
    }

    public String[][] getMatrix() {
        return matrix;
    }

    public GenerateWeightAhpDto setMatrix(String[][] matrix) {
        this.matrix = matrix;
        return this;
    }

    @Override
    public String toString() {
        return "GenerateWeightAhpDto{" +
                "nodeIds=" + Arrays.toString(nodeIds) +
                ", matrix=" + Arrays.toString(matrix) +
                '}';
    }
}
