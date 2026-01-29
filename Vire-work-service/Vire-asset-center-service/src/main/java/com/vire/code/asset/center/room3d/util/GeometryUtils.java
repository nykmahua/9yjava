package com.vire.code.asset.center.room3d.util;


import com.vire.code.asset.center.room3d.bean.Point;
import com.vire.code.asset.center.room3d.bean.room.LineSegment;
import com.vire.code.asset.center.room3d.bean.room.Point2D;

import java.util.ArrayList;
import java.util.List;

/**
 * 几何计算工具类
 * 包含距离计算、自相交检测等基础算法
 */
public class GeometryUtils {

    private static final double EARTH_RADIUS_KM = 6371.0;
    private static final double METERS_PER_KM = 1000.0;


    /**
     * 3D向量类
     */
    public static class Vector3D {
        public double x;
        public double y;
        public double z;

        public Vector3D(double x, double y, double z) {
            this.x = x; this.y = y; this.z = z;
        }

        public Vector3D(Point p) {
            // 这里需要将经纬高转换为笛卡尔坐标
            // 简化：假设小范围区域，近似处理
            this.x = p.getLongitude();
            this.y = p.getLatitude();
            this.z = p.getAltitudeOrDefault();
        }

        Vector3D subtract(Vector3D other) {
            return new Vector3D(x - other.x, y - other.y, z - other.z);
        }

        Vector3D cross(Vector3D other) {
            return new Vector3D(
                    y * other.z - z * other.y,
                    z * other.x - x * other.z,
                    x * other.y - y * other.x
            );
        }

        double dot(Vector3D other) {
            return x * other.x + y * other.y + z * other.z;
        }
    }

    /**
     * 3D平面类
     */
    public static class Plane3D {
        public Vector3D normal; // 法向量
        public double constant; // 平面方程常数

        public Plane3D(Vector3D p1, Vector3D p2, Vector3D p3) {
            Vector3D v1 = p2.subtract(p1);
            Vector3D v2 = p3.subtract(p1);
            this.normal = v1.cross(v2);
            this.constant = -normal.dot(p1);
        }

        /**
         * 计算点到平面的有向距离
         * 正值表示点在法向量指向的一侧
         */
        double signedDistance(Vector3D point) {
            return (normal.dot(point) + constant) / Math.sqrt(normal.dot(normal));
        }
    }

    /**
     * 计算三维点在多面体内（使用平面法）
     * 假设多面体是凸的，点在里面当且仅当在所有面的内侧
     */
    public static boolean isPointInConvexPolyhedron(Vector3D point, List<Plane3D> faces) {
        for (Plane3D face : faces) {
            if (face.signedDistance(point) > 1e-10) { // 点在面外
                return false;
            }
        }
        return true;
    }

    /**
     * 计算两点间的大圆距离（公里）
     * Haversine公式
     */
    public static double calculateGreatCircleDistance(
            double lon1, double lat1,
            double lon2, double lat2) {

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_KM * c;
    }
    /**
     * 计算三维直线距离（米）
     */
    public static double calculate3DDistance(
            double lon1, double lat1, double alt1,
            double lon2, double lat2, double alt2) {

        // 水平距离（米）
        double horizontalDistKm = calculateGreatCircleDistance(lon1, lat1, lon2, lat2);
        double horizontalDistM = horizontalDistKm * METERS_PER_KM;

        // 垂直距离（米）
        double verticalDistM = Math.abs(alt2 - alt1);

        // 三维直线距离
        return Math.sqrt(horizontalDistM * horizontalDistM +
                verticalDistM * verticalDistM);
    }

    /**
     * 检测多边形是否自相交
     * 使用线段相交检测算法
     */
    public static boolean isPolygonSelfIntersecting(List<Point2D> points) {
        int n = points.size();
        if (n < 4) return false; // 三角形不会自相交

        // 将多边形边转换为线段（包括最后一条从终点到起点的边）
        List<LineSegment> segments = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            Point2D p1 = points.get(i);
            Point2D p2 = points.get((i + 1) % n);
            segments.add(new LineSegment(p1, p2));
        }

        // 检查每对不相邻的线段是否相交
        for (int i = 0; i < n; i++) {
            for (int j = i + 2; j < n; j++) {
                // 跳过相邻边（共享顶点）
                if (j == n - 1 && i == 0) continue;

                if (doSegmentsIntersect(segments.get(i), segments.get(j))) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 判断两线段是否相交
     * 使用向量叉积方法
     */
    private static boolean doSegmentsIntersect(LineSegment seg1, LineSegment seg2) {
        Point2D p1 = seg1.p1, p2 = seg1.p2;
        Point2D p3 = seg2.p1, p4 = seg2.p2;

        // 计算方向
        double d1 = direction(p3, p4, p1);
        double d2 = direction(p3, p4, p2);
        double d3 = direction(p1, p2, p3);
        double d4 = direction(p1, p2, p4);

        // 检查一般情况
        if (((d1 > 0 && d2 < 0) || (d1 < 0 && d2 > 0)) &&
                ((d3 > 0 && d4 < 0) || (d3 < 0 && d4 > 0))) {
            return true;
        }

        // 检查特殊情况（共线且重叠）
        if (Math.abs(d1) < 1e-10 && onSegment(p3, p4, p1)) return true;
        if (Math.abs(d2) < 1e-10 && onSegment(p3, p4, p2)) return true;
        if (Math.abs(d3) < 1e-10 && onSegment(p1, p2, p3)) return true;
        if (Math.abs(d4) < 1e-10 && onSegment(p1, p2, p4)) return true;

        return false;
    }

    /**
     * 计算向量叉积的方向
     */
    private static double direction(Point2D pi, Point2D pj, Point2D pk) {
        return (pk.x - pi.x) * (pj.y - pi.y) - (pj.x - pi.x) * (pk.y - pi.y);
    }

    /**
     * 检查点pk是否在线段pipj上
     */
    private static boolean onSegment(Point2D pi, Point2D pj, Point2D pk) {
        return Math.min(pi.x, pj.x) <= pk.x && pk.x <= Math.max(pi.x, pj.x) &&
                Math.min(pi.y, pj.y) <= pk.y && pk.y <= Math.max(pi.y, pj.y);
    }

    /**
     * 射线法判断点是否在多边形内
     */
    public static boolean isPointInPolygon(Point2D point, List<Point2D> polygon) {
        int n = polygon.size();
        boolean inside = false;

        for (int i = 0, j = n - 1; i < n; j = i++) {
            Point2D pi = polygon.get(i);
            Point2D pj = polygon.get(j);

            // 检查点是否在边的水平范围内
            boolean intersect = ((pi.y > point.y) != (pj.y > point.y)) &&
                    (point.x < (pj.x - pi.x) * (point.y - pi.y) / (pj.y - pi.y) + pi.x);

            if (intersect) {
                inside = !inside;
            }
        }
        return inside;
    }
}

