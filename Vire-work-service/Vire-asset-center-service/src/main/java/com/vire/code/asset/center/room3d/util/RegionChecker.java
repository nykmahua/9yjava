package com.vire.code.asset.center.room3d.util;


import com.sun.glass.utils.NativeLibLoader;
import com.vire.code.asset.center.room3d.bean.Point;

import java.util.ArrayList;
import java.util.List;

// 区域判断类
public class RegionChecker {

    // 主判断方法
    public static boolean isPointInPolygon(List<Point> polygon, Point target) {
        if (polygon.size() < 3) {
            return false;
        }

        // 方法1：使用球面三角形面积法（更准确）
        return isPointInSphericalPolygonByArea(polygon, target);
    }

    // 方法1：球面三角形面积法
    private static boolean isPointInSphericalPolygonByArea(List<Point> polygon, Point target) {
        int n = polygon.size();
        double totalArea = 0.0;

        for (int i = 0; i < n; i++) {
            Point p1 = polygon.get(i);
            Point p2 = polygon.get((i + 1) % n);

            // 计算由目标点、p1、p2组成的球面三角形面积
            double triangleArea = EarthGeometry.sphericalTriangleArea(target, p1, p2);

            // 根据顶点顺序确定面积的符号
            double bearing1 = EarthGeometry.calculateBearing(target, p1);
            double bearing2 = EarthGeometry.calculateBearing(target, p2);
            double angleDiff = (bearing2 - bearing1 + 360) % 360;

            // 如果角度差大于180度，面积为负
            if (angleDiff > 180) {
                triangleArea = -triangleArea;
            }

            totalArea += triangleArea;
        }

        // 如果总面积的绝对值接近2π，点在多边形内
        return Math.abs(Math.abs(totalArea) - 2 * Math.PI) < 0.01;
    }

    // 方法2：改进的球面环绕数算法
    private static boolean isPointInSphericalPolygonByWinding(List<Point> polygon, Point target) {
        double sumAngles = 0.0;
        int n = polygon.size();

        for (int i = 0; i < n; i++) {
            Point p1 = polygon.get(i);
            Point p2 = polygon.get((i + 1) % n);

            // 计算从目标点到两个顶点的方位角
            double bearing1 = EarthGeometry.calculateBearing(target, p1);
            double bearing2 = EarthGeometry.calculateBearing(target, p2);

            // 计算角度差
            double angleDiff = bearing2 - bearing1;

            // 规范化到[-180, 180]范围
            if (angleDiff > 180) {
                angleDiff -= 360;
            } else if (angleDiff < -180) {
                angleDiff += 360;
            }

            sumAngles += angleDiff;
        }

        // 判断环绕数
        double normalizedSum = Math.abs(sumAngles);
        return normalizedSum > 180 && normalizedSum < 540; // 接近360度
    }

    // 方法3：投影法 - 将球面多边形投影到切平面（适用于小范围）
    private static boolean isPointInProjectedPolygon(List<Point> polygon, Point target) {
        // 计算多边形的平均点作为投影中心
        double centerLon = 0, centerLat = 0;
        for (Point p : polygon) {
            centerLon += p.getLongitude();
            centerLat += p.getLatitude();
        }
        centerLon /= polygon.size();
        centerLat /= polygon.size();

        // 将经纬度转换为平面坐标（使用等距圆柱投影，适用于小范围）
        List<double[]> projectedPoints = new ArrayList<>();
        for (Point p : polygon) {
            double x = (p.getLongitude() - centerLon) * Math.cos(EarthGeometry.toRadians(centerLat));
            double y = p.getLatitude() - centerLat;
            projectedPoints.add(new double[]{x, y});
        }

        // 将目标点也投影
        double targetX = (target.getLongitude() - centerLon) * Math.cos(EarthGeometry.toRadians(centerLat));
        double targetY = target.getLatitude() - centerLat;

        // 使用射线法判断
        return isPointInPolygonRayCasting(projectedPoints, targetX, targetY);
    }

    // 平面射线法
    private static boolean isPointInPolygonRayCasting(List<double[]> polygon, double x, double y) {
        int crossings = 0;
        int n = polygon.size();

        for (int i = 0; i < n; i++) {
            double[] p1 = polygon.get(i);
            double[] p2 = polygon.get((i + 1) % n);

            // 检查射线是否与边相交
            if (((p1[1] <= y && y < p2[1]) || (p2[1] <= y && y < p1[1])) &&
                    (x < (p2[0] - p1[0]) * (y - p1[1]) / (p2[1] - p1[1]) + p1[0])) {
                crossings++;
            }
        }

        return (crossings % 2 == 1);
    }

    // 检查多个目标点
    public static boolean[] checkTargetsInRegion(List<Point> regionPoints, List<Point> targets) {
        boolean[] results = new boolean[targets.size()];

        // 使用多种方法进行验证
        for (int i = 0; i < targets.size(); i++) {
            Point target = targets.get(i);

            // 使用主要方法
            boolean result1 = isPointInSphericalPolygonByArea(regionPoints, target);
            // 使用备用方法验证
            boolean result2 = isPointInSphericalPolygonByWinding(regionPoints, target);

            // 如果两个方法结果一致，使用该结果；否则使用投影法
            if (result1 == result2) {
                results[i] = result1;
            } else {
                // 使用第三种方法作为仲裁
                results[i] = isPointInProjectedPolygon(regionPoints, target);
            }
        }

        return results;
    }

    // 调试方法：打印多边形顶点
    public static void printPolygon(List<Point> polygon, String name) {
        System.out.println("多边形 " + name + " 顶点:");
        for (Point p : polygon) {
            System.out.println("  " + p);
        }
    }

    public static boolean checkSingleTarget(List<Point> regionPoints, Point target) {

        // 使用多种方法进行验证
        // 使用主要方法
        boolean result1 = isPointInSphericalPolygonByArea(regionPoints, target);
        // 使用备用方法验证
        boolean result2 = isPointInSphericalPolygonByWinding(regionPoints, target);

        // 如果两个方法结果一致，使用该结果；否则使用投影法
        if (result1 == result2) {
            return result1;
        } else {
            // 使用第三种方法作为仲裁
            result1 = isPointInProjectedPolygon(regionPoints, target);
        }


        return result1;
    }
}
