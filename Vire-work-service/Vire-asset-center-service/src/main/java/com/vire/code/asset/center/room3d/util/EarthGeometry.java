package com.vire.code.asset.center.room3d.util;

import com.vire.code.asset.center.room3d.bean.Point;

import java.util.ArrayList;
import java.util.List;

// 地球几何工具类
public class EarthGeometry {
    // 地球平均半径 (米)
    public static final double EARTH_RADIUS = 6371000.0;

    // 将角度转换为弧度
    public static double toRadians(double degrees) {
        return degrees * Math.PI / 180.0;
    }

    // 将弧度转换为角度
    public static double toDegrees(double radians) {
        return radians * 180.0 / Math.PI;
    }

    // 规范化经度到 [-180, 180] 范围
    public static double normalizeLongitude(double lon) {
        while (lon > 180) lon -= 360;
        while (lon < -180) lon += 360;
        return lon;
    }

    // 计算两个坐标点之间的球面距离 (使用Haversine公式)  不考虑海拔
    public static double calculateDistance(Point p1, Point p2) {

        double lat1Rad = toRadians(p1.getLatitude());
        double lat2Rad = toRadians(p2.getLatitude());
        double deltaLat = toRadians(p2.getLatitude() - p1.getLatitude());
        double deltaLon = toRadians(normalizeLongitude(p2.getLongitude() - p1.getLongitude()));

        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2) +
                Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                        Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS * c;
    }

    // 计算球面上的方位角（从点from到点to）
    public static double calculateBearing(Point from, Point to) {
        double lat1 = toRadians(from.getLatitude());
        double lat2 = toRadians(to.getLatitude());
        double deltaLon = toRadians(normalizeLongitude(to.getLongitude() - from.getLongitude()));

        double y = Math.sin(deltaLon) * Math.cos(lat2);
        double x = Math.cos(lat1) * Math.sin(lat2) -
                Math.sin(lat1) * Math.cos(lat2) * Math.cos(deltaLon);

        double bearing = Math.atan2(y, x);
        return (toDegrees(bearing) + 360) % 360;
    }

    // 计算三个点的球面三角形面积（使用球面三角学）
    public static double sphericalTriangleArea(Point A, Point B, Point C) {
        // 转换为单位球面上的点
        double[] a = toCartesian(A);
        double[] b = toCartesian(B);
        double[] c = toCartesian(C);

        // 计算球面三角形的边长（角度）
        double alpha = angleBetween(b, c);
        double beta = angleBetween(c, a);
        double gamma = angleBetween(a, b);

        // 计算球面角
        double cosAlpha = Math.cos(alpha);
        double cosBeta = Math.cos(beta);
        double cosGamma = Math.cos(gamma);

        // 球面三角形面积公式
        double numerator = cosAlpha + cosBeta * cosGamma;
        double denominator = Math.sin(beta) * Math.sin(gamma);
        double cosA = numerator / denominator;

        return Math.acos(Math.max(-1, Math.min(1, cosA)));
    }

    // 转换为单位球面上的直角坐标
    private static double[] toCartesian(Point p) {
        double latRad = toRadians(p.getLatitude());
        double lonRad = toRadians(p.getLongitude());

        double x = Math.cos(latRad) * Math.cos(lonRad);
        double y = Math.cos(latRad) * Math.sin(lonRad);
        double z = Math.sin(latRad);

        return new double[]{x, y, z};
    }

    // 计算两个向量之间的角度
    private static double angleBetween(double[] v1, double[] v2) {
        double dot = v1[0]*v2[0] + v1[1]*v2[1] + v1[2]*v2[2];
        return Math.acos(Math.max(-1, Math.min(1, dot)));
    }

    // 提供给外部的API方法
    public static boolean checkSingleTarget(List<Point> regionPoints, Point target) {
        return RegionChecker.checkSingleTarget(regionPoints, target);
    }

    public static boolean[] checkMultipleTargets(List<Point> regionPoints, List<Point> targets) {
        return RegionChecker.checkTargetsInRegion(regionPoints, targets);
    }

    public static void main(String[] args) {
        // 示例1: 创建一个四边形区域
        List<Point> region = new ArrayList<>();
        region.add(new Point("P1", 98.73686503345061, 6.69182582816091, 0.0));
        region.add(new Point("P2", 106.21930369311042, 5.94209402776187, 0.0));
        region.add(new Point("P3", 105.23607349425616, -0.4799766757875874, 0.0));
        region.add(new Point("P4", 97.44955882282989, 0.9648351150333668, 0.0));

        // 创建目标点
        List<Point> targets = new ArrayList<>();
        targets.add(new Point("行场",  104.119003, 1.121030, 0.0));
        targets.add(new Point("土场", 103.669998,  1.6410310, 0.0));
        targets.add(new Point("瓜场", 98.870566,  3.637847, 0.0));
        targets.add(new Point("苏场", 101.549004,  3.130580, 0.0));
        targets.add(new Point("新场", 103.994003,  1.350190, 0.0));
        targets.add(new Point("槟场", 100.276185,  5.296303, 0.0));


        // 检查目标点是否在区域内
        boolean[] results =checkMultipleTargets(region, targets);

        // 输出结果
        System.out.println("目标点检查结果:");
        for (int i = 0; i < targets.size(); i++) {
            System.out.printf("目标点 %s (%s): %s%n",
                    targets.get(i).getName(),
                    targets.get(i).getLongitude() + "," + targets.get(i).getLatitude(),
                    results[i] ? "在区域内" : "不在区域内");
        }
    }
}