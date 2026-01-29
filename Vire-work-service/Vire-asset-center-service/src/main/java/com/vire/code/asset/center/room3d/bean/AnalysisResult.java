package com.vire.code.asset.center.room3d.bean;

import lombok.Data;

import java.util.List;

/**
 * 分析结果
 */
@Data
public class AnalysisResult {

    // Getter方法
    //区域内的坐标点
    private boolean isInside;
    private String spatialType;
    private List<DistanceToInput> distances;

    public AnalysisResult(boolean isInside, String spatialType,
                          List<DistanceToInput> distances) {
        this.isInside = isInside;
        this.spatialType = spatialType;
        this.distances = distances;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("空间类型: ").append(spatialType).append("\n");
        sb.append("目标点是否在空间内: ").append(isInside ? "是" : "否").append("\n");
        sb.append("距离信息:\n");
        for (DistanceToInput dist : distances) {
            sb.append("  ").append(dist.toString()).append("\n");
        }
        return sb.toString();
    }
}