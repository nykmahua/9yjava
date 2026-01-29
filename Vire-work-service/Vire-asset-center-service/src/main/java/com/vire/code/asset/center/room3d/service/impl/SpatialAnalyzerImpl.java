package com.vire.code.asset.center.room3d.service.impl;



import com.vire.code.asset.center.room3d.bean.AnalysisResult;

import com.vire.code.asset.center.room3d.bean.DistanceToInput;


import com.vire.code.asset.center.room3d.bean.Point;
import com.vire.code.asset.center.room3d.bean.room.Point2D;
import com.vire.code.asset.center.room3d.bean.room.Position;
import com.vire.code.asset.center.room3d.exception.SpatialAnalysisException;
import com.vire.code.asset.center.room3d.service.SpatialAnalyzer;
import com.vire.code.asset.center.room3d.util.EarthGeometry;
import com.vire.code.asset.center.room3d.util.GeometryUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 主分析器实现
 */
@Service
public class SpatialAnalyzerImpl implements SpatialAnalyzer {

    private static final double DEFAULT_RADIUS_KM = 200.0;

    @Override
    public AnalysisResult analyze(List<Point> inputPoints,
                                  Point targetPoint,
                                  Double heightM,
                                  Double radiusKm) {

        //返回的结果，null 表示不在区域范围内
        AnalysisResult analysisResult = null;

        // 1. 参数校验
        validateInput(inputPoints, targetPoint);

        // 2. 获取实际使用的半径
        double actualRadiusKm = (radiusKm != null && radiusKm != 0.0)? radiusKm : DEFAULT_RADIUS_KM;

        // 3. 根据点数决定空间类型和判断逻辑
        int pointCount = inputPoints.size();
        String spatialType;
        boolean isInside;

        // 4. 计算到每个输入点的距离（这是所有情况都要做的）
        List<DistanceToInput> distances = null;

        // 4. 分情况处理
        if (pointCount == 1) {
            // 单点情况
            if (heightM == null || heightM == 0) {
                spatialType = "CIRCLE";
                isInside = checkPointInCircle(inputPoints.get(0), targetPoint, actualRadiusKm);
            } else {
                spatialType = "CYLINDER";
                isInside = checkPointInCylinder(inputPoints.get(0), targetPoint, actualRadiusKm, heightM);
            }
        }
        else if (pointCount == 2) {
            // 两点情况
            if (heightM == null || heightM == 0) {
                spatialType = "RECTANGLE";
                isInside = checkPointInRectangle(inputPoints, targetPoint);
            } else {
                spatialType = "BOX";
                isInside = checkPointInBox(inputPoints, targetPoint, heightM);
            }
        }
        else {
            // 多点情况（≥3）
            // 先检查多边形是否自相交
            checkPolygonValidity(inputPoints);

            if (heightM == null || heightM == 0) {
                spatialType = "POLYGON";
//                  isInside = checkPointInPolygon(inputPoints, targetPoint);
                  isInside = EarthGeometry.checkSingleTarget(inputPoints, targetPoint);
            } else {
                spatialType = "PRISM";
                isInside = checkPointInPrismVersion2(inputPoints, targetPoint, heightM);
            }
        }

        distances = calculateAllDistances(inputPoints, targetPoint);
        analysisResult = new AnalysisResult(isInside, spatialType, distances);

        // 6. 返回结果
        return analysisResult;
    }

    /**
     * 输入验证
     */
    private void validateInput(List<Point> inputPoints, Point targetPoint) {
        if (inputPoints == null || inputPoints.isEmpty()) {
            throw new SpatialAnalysisException("输入点不能为空");
        }
        if (targetPoint == null) {
            throw new SpatialAnalysisException("目标点不能为空");
        }
    }

    /**
     * 计算目标点到所有输入点的距离
     */
    private List<DistanceToInput> calculateAllDistances(
            List<Point> inputPoints, Point targetPoint) {

        List<DistanceToInput> distances = new ArrayList<>();

        for (Point input : inputPoints) {
            // 使用默认高度（null转为0）
            double inputAlt = input.getAltitudeOrDefault();
            double targetAlt = targetPoint.getAltitudeOrDefault();

            // 计算水平距离（公里）
            double horizontalDistKm = GeometryUtils.calculateGreatCircleDistance(
                    input.getLongitude(), input.getLatitude(),
                    targetPoint.getLongitude(), targetPoint.getLatitude()
            );

            // 计算垂直距离（米）
            double verticalDistM = Math.abs(targetAlt - inputAlt);

            // 计算三维直线距离（米）
            double directDistM = GeometryUtils.calculate3DDistance(
                    input.getLongitude(), input.getLatitude(), inputAlt,
                    targetPoint.getLongitude(), targetPoint.getLatitude(), targetAlt
            );

            // 创建距离对象
            DistanceToInput distance = new DistanceToInput(input.getName(),
                    input.getLongitude(), input.getLatitude(), inputAlt,
                    horizontalDistKm, verticalDistM, directDistM
            );

            distances.add(distance);
        }

        return distances;
    }
    /**
     * 检查多边形是否有效（不自相交）
     */
    private void checkPolygonValidity(List<Point> inputPoints) {
        // 转换为2D点用于几何计算
        List<Point2D> points2D = new ArrayList<>();
        for (Point input : inputPoints) {
            points2D.add(new Point2D(input));
        }

        if (GeometryUtils.isPolygonSelfIntersecting(points2D)) {
            throw new SpatialAnalysisException(
                    "多边形自相交，无法构成有效区域。请检查输入点的顺序。");
        }
    }

    /**
     * 判断点是否在圆形内（2D）
     */
    private boolean checkPointInCircle(Point center, Point point, double radiusKm) {
        double distanceKm = GeometryUtils.calculateGreatCircleDistance(
                center.getLongitude(), center.getLatitude(),
                point.getLongitude(), point.getLatitude()
        );
        return distanceKm <= radiusKm;
    }

    /**
     * 判断点是否在圆柱内（3D）
     * 圆柱：圆形底面 + 垂直高度（简化处理为垂直圆柱）
     */
    private boolean checkPointInCylinder(Point center, Point point,
                                         double radiusKm, double heightM) {
        // 1. 检查水平投影是否在圆内
        double distanceKm = GeometryUtils.calculateGreatCircleDistance(
                center.getLongitude(), center.getLatitude(),
                point.getLongitude(), point.getLatitude()
        );

        if (distanceKm > radiusKm) {
            return false;
        }

        // 2. 检查高度是否在圆柱范围内
        double centerAlt = center.getAltitudeOrDefault();
        double pointAlt = point.getAltitudeOrDefault();

        // 圆柱高度范围：[centerAlt, centerAlt + heightM]
        return pointAlt >= centerAlt && pointAlt <= (centerAlt + heightM);
    }

    /**
     * 判断点是否在矩形内（2D）
     * 矩形由两个对角点定义
     */
    private boolean checkPointInRectangle(List<Point> corners, Point point) {
        if (corners.size() != 2) {
            throw new SpatialAnalysisException("矩形需要恰好2个点");
        }

        Point p1 = corners.get(0);
        Point p2 = corners.get(1);

        // 确定矩形的经纬度边界
        double minLon = Math.min(p1.getLongitude(), p2.getLongitude());
        double maxLon = Math.max(p1.getLongitude(), p2.getLongitude());
        double minLat = Math.min(p1.getLatitude(), p2.getLatitude());
        double maxLat = Math.max(p1.getLatitude(), p2.getLatitude());

        double pointLon = point.getLongitude();
        double pointLat = point.getLatitude();

        // 检查点是否在矩形边界内
        return pointLon >= minLon && pointLon <= maxLon &&
                pointLat >= minLat && pointLat <= maxLat;
    }


    /**
     * 判断点是否在长方体（BOX）内（3D）
     * 由两个对角点定义的长方体
     */
    private boolean checkPointInBox(List<Point> corners, Point point, double heightM) {
        if (corners.size() != 2) {
            throw new SpatialAnalysisException("长方体需要恰好2个点");
        }

        Point p1 = corners.get(0);
        Point p2 = corners.get(1);

        // 1. 检查水平投影是否在矩形内
        if (!checkPointInRectangle(corners, point)) {
            return false;
        }

        // 2. 检查高度是否在长方体范围内
        double minAlt = Math.min(p1.getAltitudeOrDefault(), p2.getAltitudeOrDefault());
        double maxAlt = Math.max(p1.getAltitudeOrDefault(), p2.getAltitudeOrDefault()) + heightM;
        double pointAlt = point.getAltitudeOrDefault();

        return pointAlt >= minAlt && pointAlt <= maxAlt;
    }


    /**
     *  判断点在 区域内的位置
     * @param areaPoints 组成区域的点
     * @param point 目标点
     * @return 返回位置的枚举值
     */
    public Position checkPosition(List<Point> areaPoints, Point point){
        //计算点相对于区域的高度关系
        double pointHeight = point.getAltitudeOrDefault();
        double areaHeight = calculateAreaHeight(areaPoints);

        //高度判断位置
        double diff = pointHeight - areaHeight;
        if(Math.abs(diff) < 0.01){ //10厘米容差
            // 在区域内，高度接近
            return Position.INSIDE;
        }else if(diff > 0){
            return Position.ABOVE; //在区域上方
        }else {
            return Position.BLOW; //在区域下方
        }
    }

    //取平面平均高度
    private double calculateAreaHeight(List<Point> area) {
        //取平均高度
        double sum = 0;
        for (Point p : area) {
            sum += p.getAltitudeOrDefault();
        }
        return sum/area.size();
    }

    /**
     * 判断点是否在多边形内（2D）
     */
    private boolean checkPointInPolygon(List<Point> polygonPoints, Point point) {
        // 转换为2D点
        List<Point2D> polygon2D = new ArrayList<>();
        for (Point input : polygonPoints) {
            polygon2D.add(new Point2D(input));
        }

        Point2D point2D = new Point2D(point.getLongitude(), point.getLatitude());

        return GeometryUtils.isPointInPolygon(point2D, polygon2D);
    }

    /**
     * 版本V2 不创建三维空间，判断点到面的状态，面的高度无限大，当点在面上或内时小于高度则在这个三维的空间内
     * 判断点是否在棱柱内（3D）- 核心复杂方法
     * 棱柱由多边形底面 + 高度生成
     */
    private boolean checkPointInPrismVersion2(List<Point> basePoints, Point point, double heightM) {

        //1.是否在区域内
        boolean isInside = EarthGeometry.checkSingleTarget(basePoints, point);

        if(isInside){
            //2.在区域内，算出在底面 上面还是底面 下面
            Position position = checkPosition(basePoints, point);

            //3.找出所有不符合条件返回false
            if (position == Position.ABOVE) { //在区域上方但是超过了空间最大高度
                //区域的平均高度
                double areaHeight = calculateAreaHeight(basePoints);
                return !((point.getAltitude() - areaHeight) > heightM);
            }else return position != Position.BLOW; //在区域下方
        }
        return false;
    }

    /**
     *  版本V1，是根据点生成3维空间，判断点到三维空间
     * 判断点是否在棱柱内（3D）- 核心复杂方法
     * 棱柱由多边形底面 + 高度生成
     */
    private boolean checkPointInPrismVersion1(List<Point> basePoints, Point point, double heightM) {
        int n = basePoints.size();

        // 1. 构建棱柱的所有顶点
        List<GeometryUtils.Vector3D> vertices = new ArrayList<>();

        // 底面顶点
        for (Point base : basePoints) {
            vertices.add(new GeometryUtils.Vector3D(base));
        }

        // 顶面顶点（在底面基础上增加高度）
        for (Point base : basePoints) {
            GeometryUtils.Vector3D baseVert = new GeometryUtils.Vector3D(base);
            // 注意：这里垂直向上延伸，形成垂直棱柱
            GeometryUtils.Vector3D topVert = new GeometryUtils.Vector3D(
                    baseVert.x,
                    baseVert.y,
                    baseVert.z + heightM
            );
            vertices.add(topVert);
        }

        // 2. 构建棱柱的面（凸多面体的面）
        List<GeometryUtils.Plane3D> faces = new ArrayList<>();

        // a) 底面（法向量向下）
        List<GeometryUtils.Vector3D> bottomFaceVerts = vertices.subList(0, n);
        faces.add(createPlaneFromPolygon(bottomFaceVerts, false));

        // b) 顶面（法向量向上）
        List<GeometryUtils.Vector3D> topFaceVerts = vertices.subList(n, 2 * n);
        faces.add(createPlaneFromPolygon(topFaceVerts, true));

        // c) 侧面（n个矩形面）
        for (int i = 0; i < n; i++) {
            int next = (i + 1) % n;
            GeometryUtils.Vector3D p1 = vertices.get(i);       // 底面点i
            GeometryUtils.Vector3D p2 = vertices.get(next);    // 底面点i+1
            GeometryUtils.Vector3D p3 = vertices.get(n + next);// 顶面对应点i+1
            // 每个侧面由4个点组成，取3个点定义平面
            faces.add(new GeometryUtils.Plane3D(p1, p2, p3));
        }

        // 3. 判断点是否在凸多面体内
        GeometryUtils.Vector3D point3D = new GeometryUtils.Vector3D(
                point.getLongitude(),
                point.getLatitude(),
                point.getAltitudeOrDefault()
        );
        boolean pointInConvexPolyhedron = GeometryUtils.isPointInConvexPolyhedron(point3D, faces);
        if(pointInConvexPolyhedron){
            System.out.println("pointInConvexPolyhedron");
        }
        return GeometryUtils.isPointInConvexPolyhedron(point3D, faces);
    }


    /**
     * 从多边形顶点创建平面
     * @param vertices 多边形顶点（按顺序）
     * @param reverseNormal 是否反转法向量方向
     */
    private GeometryUtils.Plane3D createPlaneFromPolygon(
            List<GeometryUtils.Vector3D> vertices, boolean reverseNormal) {

        if (vertices.size() < 3) {
            throw new SpatialAnalysisException("创建平面需要至少3个点");
        }

        // 取前3个点定义平面
        GeometryUtils.Vector3D p1 = vertices.get(0);
        GeometryUtils.Vector3D p2 = vertices.get(1);
        GeometryUtils.Vector3D p3 = vertices.get(2);

        GeometryUtils.Plane3D plane = new GeometryUtils.Plane3D(p1, p2, p3);

        // 如果需要反转法向量方向
        if (reverseNormal) {
            plane.normal = new GeometryUtils.Vector3D(
                    -plane.normal.x, -plane.normal.y, -plane.normal.z
            );
            plane.constant = -plane.constant;
        }

        return plane;
    }



    public static void main(String[] args) {
        ArrayList<Point> inputPoints = new ArrayList<>();

        //目标点
//        //在区域内的坐标
//        TargetPoint targetPoint = new TargetPoint(108.9586,34.2655,440.0,"target");

        //在区域外的坐标
        Point targetPoint = new Point("target",9720,34.2750,450.0);
        SpatialAnalyzerImpl spatialAnalyzer = new SpatialAnalyzerImpl();

        System.out.println("******************一个坐标输入******************");
        inputPoints.add(new Point("p1",108.9534,34.2642,400.0));
        //平面
        System.out.println("========================二维平面===============================");
        //圆默认半径200KM
        AnalysisResult circleAnalyze2D = spatialAnalyzer.analyze(inputPoints, targetPoint, null, null);
        System.out.println(circleAnalyze2D.toString());
        System.out.println("========================三维空间==============================");
        //三维空间
        AnalysisResult circleAnalyze3D = spatialAnalyzer.analyze(inputPoints, targetPoint, 100.0, null);
        System.out.println(circleAnalyze3D.toString());


        System.out.println("******************二个坐标输入******************");
        inputPoints.add(new Point("p2",108.9657,34.2718,420.0));
        //平面
        System.out.println("========================二维平面===============================");
        //对角矩阵
        AnalysisResult juZhenAnalyze2D = spatialAnalyzer.analyze(inputPoints, targetPoint, null, null);
        System.out.println(juZhenAnalyze2D.toString());
        System.out.println("========================三维空间==============================");
        //三维空间
        AnalysisResult juZhenAnalyze3D = spatialAnalyzer.analyze(inputPoints, targetPoint, 100.0, null);
        System.out.println(juZhenAnalyze3D.toString());



        System.out.println("******************三个及三个以上坐标输入******************");
        inputPoints.add(new Point("p3",108.9592,34.2605,390.0));
        //平面
        System.out.println("========================二维平面===============================");
        AnalysisResult analyze2D = spatialAnalyzer.analyze(inputPoints, targetPoint, null, null);
        System.out.println(analyze2D.toString());
        System.out.println("========================三维空间==============================");
        //三维空间
        AnalysisResult analyze3D = spatialAnalyzer.analyze(inputPoints, targetPoint, 100.0, null);
        System.out.println(analyze3D.toString());
    }


}