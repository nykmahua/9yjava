package com.vire.code.asset.center.room3d.service;



import com.vire.code.asset.center.room3d.bean.AnalysisResult;
import com.vire.code.asset.center.room3d.bean.Point;


import java.util.List;


// 2. 主分析接口
public interface SpatialAnalyzer {
    /**
     * @param inputPoints 输入点（至少1个）
     * @param targetPoint 目标点
     * @param heightM 可选，赋予空间的高度/厚度（米）。null则生成2D图形。
     * @param radiusKm 可选，单点时的圆半径（公里），默认200
     * @return 分析结果
     */
    AnalysisResult analyze(List<Point> inputPoints,
                           Point targetPoint,
                           Double heightM,
                           Double radiusKm);
}