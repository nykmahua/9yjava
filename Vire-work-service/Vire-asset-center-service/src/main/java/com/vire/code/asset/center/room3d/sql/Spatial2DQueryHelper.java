package com.vire.code.asset.center.room3d.sql;




import com.vire.code.asset.center.room3d.bean.Point;

import java.util.*;

/**
 * 纯2D空间范围查询工具
 * 只计算经纬度范围，不处理高度
 */
public class Spatial2DQueryHelper {

    private static final double DEFAULT_RADIUS_KM = 200.0;
    private static final double SAFETY_MARGIN = 0.001; // 约100米
    private static final double KM_PER_DEGREE = 111.0;

    /**
     * 生成纯2D SQL WHERE条件（无高度）
     */
    public static double[] generate2DSQLCondition(List<Point> inputPoints, Double radiusKm) {
      return  calculate2DBounds(inputPoints, radiusKm);
    //    return build2DSQLCondition(bounds);
    }



    /**
     * 核心：计算2D边界 [minLon, maxLon, minLat, maxLat]
     */
    private static double[] calculate2DBounds(List<Point> inputPoints, Double radiusKm) {
        if (inputPoints == null || inputPoints.isEmpty()) {
            throw new IllegalArgumentException("输入点不能为空");
        }

        int pointCount = inputPoints.size();

        // 根据点数选择计算方法
        if (pointCount == 1) {
            // 单点：圆形范围
            return calculateCircleBounds(inputPoints.get(0),
                    (radiusKm != null ? radiusKm : DEFAULT_RADIUS_KM));
        }
        else if (pointCount == 2) {
            // 两点：矩形范围
            return calculateRectangleBounds(inputPoints.get(0), inputPoints.get(1));
        }
        else {
            // 多点：多边形外接矩形范围
            return calculatePolygonBounds(inputPoints);
        }
    }

    /**
     * 1. 圆形范围
     */
    private static double[] calculateCircleBounds(Point center, double radiusKm) {
        double latDelta = radiusKm / KM_PER_DEGREE;
        double lonDelta = radiusKm / (KM_PER_DEGREE * Math.cos(Math.toRadians(center.getLatitude())));

        return new double[]{
                center.getLongitude() - lonDelta - SAFETY_MARGIN, // minLon
                center.getLongitude() + lonDelta + SAFETY_MARGIN, // maxLon
                center.getLatitude() - latDelta - SAFETY_MARGIN,  // minLat
                center.getLatitude() + latDelta + SAFETY_MARGIN   // maxLat
        };
    }

    /**
     * 2. 矩形范围
     */
    private static double[] calculateRectangleBounds(Point p1, Point p2) {
        return new double[]{
                Math.min(p1.getLongitude(), p2.getLongitude()) - SAFETY_MARGIN, // minLon
                Math.max(p1.getLongitude(), p2.getLongitude()) + SAFETY_MARGIN, // maxLon
                Math.min(p1.getLatitude(), p2.getLatitude()) - SAFETY_MARGIN,   // minLat
                Math.max(p1.getLatitude(), p2.getLatitude()) + SAFETY_MARGIN    // maxLat
        };
    }

    /**
     * 3. 多边形外接矩形范围
     */
    private static double[] calculatePolygonBounds(List<Point> points) {
        double minLon = Double.MAX_VALUE, maxLon = -Double.MAX_VALUE;
        double minLat = Double.MAX_VALUE, maxLat = -Double.MAX_VALUE;

        for (Point point : points) {
            double lon = point.getLongitude();
            double lat = point.getLatitude();

            minLon = Math.min(minLon, lon);
            maxLon = Math.max(maxLon, lon);
            minLat = Math.min(minLat, lat);
            maxLat = Math.max(maxLat, lat);
        }

        return new double[]{
                minLon - SAFETY_MARGIN,  // minLon
                maxLon + SAFETY_MARGIN,  // maxLon
                minLat - SAFETY_MARGIN,  // minLat
                maxLat + SAFETY_MARGIN   // maxLat
        };
    }

    /**
     * 构建纯2D SQL条件
     */
    private static String build2DSQLCondition(double[] bounds) {
        return String.format("longitude BETWEEN %.6f AND %.6f AND latitude BETWEEN %.6f AND %.6f",
                bounds[0], bounds[1], bounds[2], bounds[3]);
    }

    /**
     * 获取边界参数（用于PreparedStatement）
     */
    public static Map<String, Double> getBoundsParameters(List<Point> inputPoints,
                                                          Double radiusKm) {
        double[] bounds = calculate2DBounds(inputPoints, radiusKm);

        Map<String, Double> params = new HashMap<>();
        params.put("minLon", bounds[0]);
        params.put("maxLon", bounds[1]);
        params.put("minLat", bounds[2]);
        params.put("maxLat", bounds[3]);

        return params;
    }

    /**
     * 生成带占位符的SQL（防SQL注入）
     */
    public static String generatePreparedSQL() {
        return "longitude BETWEEN ? AND ? AND latitude BETWEEN ? AND ?";
    }

    public static void main(String[] args) {
        // 示例1：圆形范围查询（单点）
        List<Point> circlePoints = Arrays.asList(
                new Point("天安门", 116.397428, 39.90923,0.0)
        );
//        String circleSQL = Spatial2DQueryHelper.generate2DSQLCondition(circlePoints, 5.0);
//        System.out.println(circleSQL);
// 结果：longitude BETWEEN 116.352128 AND 116.442728 AND latitude BETWEEN 39.863184 AND 39.955276

// 示例2：矩形范围查询（两点）
        List<Point> rectPoints = Arrays.asList(
                new Point("左下",  116.397428, 39.90923, 50.0),
                new Point("右上" , 116.407428, 39.91923, 80.0)
        );
//        String rectSQL = Spatial2DQueryHelper.generate2DSQLCondition(rectPoints, null);
//        System.out.println(rectSQL);
// 结果：longitude BETWEEN 116.396428 AND 116.408428 AND latitude BETWEEN 39.908230 AND 39.920230

// 示例3：多边形范围查询
        List<Point> polygonPoints = Arrays.asList(
                new Point("点1",  116.397428, 39.90923, 100.0),
                new Point("点2",  116.407428, 39.90923, 120.0),
                new Point("点3",  116.402428, 39.91423, 110.0)
        );
//        String polygonSQL = Spatial2DQueryHelper.generate2DSQLCondition(polygonPoints, null);
//        System.out.println(polygonSQL);
// 结果：longitude BETWEEN 116.396428 AND 116.408428 AND latitude BETWEEN 39.908230 AND 39.915230

// 安全查询方式（PreparedStatement）
        Map<String, Double> params = Spatial2DQueryHelper.getBoundsParameters(polygonPoints, null);
        String safeSQL = "SELECT * FROM points WHERE " + Spatial2DQueryHelper.generatePreparedSQL();
// 执行：jdbcTemplate.query(safeSQL,
//        new Object[]{params.get("minLon"), params.get("maxLon"),
//                     params.get("minLat"), params.get("maxLat")}, rowMapper);
    }
}