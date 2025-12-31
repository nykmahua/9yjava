package com.vire.code.scenario.core.utils;

import cn.hutool.core.date.StopWatch;
import javafx.geometry.Point3D;
import org.jetbrains.annotations.NotNull;
import org.locationtech.proj4j.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class EarthPositionCalculateUtil {

    // 地球半径
    private static final double R = 6371e3;

    private static final CoordinateConverter converter4326 = new CoordinateConverter("EPSG:4326", "EPSG:3857");
    private static final CoordinateConverter converter3857 = new CoordinateConverter("EPSG:3857", "EPSG:4326");
    private static final Logger log = LoggerFactory.getLogger(EarthPositionCalculateUtil.class);


    public static List<List<Point3D>> pointListByGrid(double longitude, double latitude, double distance, int xCount, int yCount) {
        StopWatch stopWatch = new StopWatch("计算区域规划网格");
        stopWatch.start("开始执行计算网格");
        List<List<Point3D>> result = new ArrayList<>();

        double[] originPoint = ll2xy(longitude, latitude);
        double x = originPoint[0];
        double y = originPoint[1];

        for (int j = 0; j < yCount; j++) {
            double leftTopY, rightTopY, leftBottomY, rightBottomY;
            leftTopY = rightTopY = y - j * distance;
            leftBottomY = rightBottomY = y - (j + 1) * distance;
            for (int i = 0; i < xCount; i++) {
                double leftTopX, leftBottomX, rightTopX, rightBottomX;
                leftTopX = leftBottomX = x + i * distance;
                rightTopX = rightBottomX = x + (i + 1) * distance;

                double[] ltLLA = xy2ll(leftTopX, leftTopY);
                double[] rtLLA = xy2ll(rightTopX, rightTopY);
                double[] lbLLA = xy2ll(leftBottomX, leftBottomY);
                double[] rbLLA = xy2ll(rightBottomX, rightBottomY);

                result.add(Arrays.asList(
                        new Point3D(ltLLA[0], ltLLA[1], 0),
                        new Point3D(rtLLA[0], rtLLA[1], 0),
                        new Point3D(rbLLA[0], rbLLA[1], 0),
                        new Point3D(lbLLA[0], lbLLA[1], 0)
                ));
            }
        }
        stopWatch.stop();
        log.info("计算网格耗时:{}",stopWatch.getTotalTimeSeconds());
        return result;
    }

    /**
     * 网格坐标列表
     *
     * @param x
     * @param y
     * @param xCount
     * @param yCount
     * @return
     */
    public static List<List<Point3D>> pointListByGridNew(double x, double y, int xCount, int yCount) {
        List<List<Point3D>> result = new ArrayList<>();
        double deg = 1.0 / xCount;
        for (int j = 0; j < yCount; j++) {
            double leftTopY, rightTopY, leftBottomY, rightBottomY;
            leftTopY = rightTopY = y - j * deg;
            leftBottomY = rightBottomY = y - (j + 1) * deg;
            for (int i = 0; i < xCount; i++) {
                double leftTopX, leftBottomX, rightTopX, rightBottomX;
                leftTopX = leftBottomX = x + i * deg;
                rightTopX = rightBottomX = x + (i + 1) * deg;
                result.add(Arrays.asList(
                        new Point3D(leftTopX, leftTopY, 0),
                        new Point3D(rightTopX, rightTopY, 0),
                        new Point3D(rightBottomX, rightBottomY, 0),
                        new Point3D(leftBottomX, leftBottomY, 0)
                ));
            }
        }
        return result;
    }

    private static double[] ll2xy(double lon, double lat) {
        return converter4326.convert(lon, lat);
    }

    private static double[] xy2ll(double x, double y) {
        return converter3857.convert(x, y);
    }

    private static Point3D getFromCache(int i, int j, Point3D[][] cache) {
        if (i < cache.length) {
            Point3D[] tmp = cache[i];
            if (j < tmp.length) {
                return tmp[j];
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    private static void cache(int i, int j, Point3D point3D, Point3D[][] cache) {
        if (i < cache.length) {
            Point3D[] tmp = cache[i];
            if (j < tmp.length) {
                tmp[j] = point3D;
            }
        }
    }

    /**
     * 根据角度, 经纬度, 距离,计算出下一点的经纬度
     *
     * @param angle
     * @param longitude
     * @param latitude
     * @param distance
     * @return void
     * @author
     * @description:
     * @date 2022/7/26 15:52
     */
    @NotNull
    public static Point3D brokenLine(double angle, double longitude, double latitude, double distance) {
        double dis = distance / R;
        // 转换radian
        angle = Math.toRadians(angle);
        latitude = Math.toRadians(latitude);
        longitude = Math.toRadians(longitude);
        double lat = Math.asin(Math.sin(latitude) * Math.cos(dis) + Math.cos(latitude) * Math.sin(dis) * Math.cos(angle));
        double lon = longitude + Math.atan2(Math.sin(angle) * Math.sin(dis) * Math.cos(latitude), Math.cos(dis) - Math.sin(latitude) * Math.sin(lat));
        lat = Math.toDegrees(lat);
        lon = Math.toDegrees(lon);
        // 规范化经度(-180~180)
        lon = ((lon + 180) % 360 + 360) % 360 - 180;
        return new Point3D(lon, lat, 0.0);
    }

    public static double calculateDistance(double lon1, double lat1, double lon2, double lat2) {
        double lat1Rad = Math.toRadians(lat1);
        double lon1Rad = Math.toRadians(lon1);
        double lat2Rad = Math.toRadians(lat2);
        double lon2Rad = Math.toRadians(lon2);

        double dLat = lat2Rad - lat1Rad;
        double dLon = lon2Rad - lon1Rad;

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) + Math.cos(lat1Rad) * Math.cos(lat2Rad) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EarthPositionCalculateUtil.R * c;
    }

    /**
     * 经纬度转度分秒
     *
     * @param decimalDegrees
     * @return
     */
    public static String decimalToDms(double decimalDegrees) {
        int sign = (decimalDegrees < 0) ? -1 : 1;
        double abs = Math.abs(decimalDegrees);
        int degrees = (int) abs;
        double fractional = abs - degrees;
        int minutes = (int) (fractional * 60);
        double seconds = (fractional * 60 - minutes) * 60;
        return String.format("%s%d:%d:%.4f", sign < 0 ? "-" : "", degrees, minutes, seconds);
    }

    /**
     * 度分秒转经纬度
     *
     * @param str
     * @return
     */
    public static String dmsToDecimal(String str) {
        String[] degStr = str.split(":");
        double degree = Double.parseDouble(degStr[0]);
        double minute = Double.parseDouble(degStr[1]);
        double second = Double.parseDouble(degStr[2]);
        double result = degree + minute / 60 + second / 3600;
        return String.valueOf(result);
    }

    /**
     * 计算两点间的方位角
     *
     * @param lonA
     * @param latA
     * @param lonB
     * @param latB
     * @return
     */
    public static double calculateAzimuth(double lonA, double latA, double lonB, double latB) {
        // 度转弧度
        double lonARad = Math.toRadians(lonA);
        double latARad = Math.toRadians(latA);
        double lonBRad = Math.toRadians(lonB);
        double latBRad = Math.toRadians(latB);
        // 计算经度和纬度差+
        double deltaLon = lonBRad - lonARad;
        // 核心公式计算方位角
        double y = Math.sin(deltaLon) * Math.cos(latBRad);
        double x = Math.cos(latARad) * Math.sin(latBRad) - Math.sin(latARad) * Math.cos(latBRad) * Math.cos(deltaLon);
        double azimuthRad = Math.atan2(y, x);
        // 弧度转度，并修改为0度~360度
        double azimuthDeg = Math.toDegrees(azimuthRad);
        return (azimuthDeg + 360) % 360;
    }

    static class CoordinateConverter {
        private final CoordinateTransform transform;

        public CoordinateConverter(String sourceEPSG, String targetEPSG) {
            CoordinateReferenceSystem sourceCRS = new CRSFactory().createFromName(sourceEPSG);
            CoordinateReferenceSystem targetCRS = new CRSFactory().createFromName(targetEPSG);
            this.transform = new CoordinateTransformFactory().createTransform(sourceCRS, targetCRS);
        }

        public double[] convert(double lon, double lat) {
            ProjCoordinate source = new ProjCoordinate(lon, lat);
            ProjCoordinate target = new ProjCoordinate();
            transform.transform(source, target);
            return new double[]{target.x, target.y};
        }
    }

//    public static void main(String[] args) {
//        List<List<Point3D>> point3DS = pointListByGrid(97.18432584881607, 44.981337464453546, 800_000, 2, 2);
//        point3DS.forEach(a -> {
//            Point3D point3D = a.get(0);
//            System.out.printf("%-50s", point3D.getX() + "," + point3D.getY());
//            point3D = a.get(1);
//            System.out.printf("%-50s", point3D.getX() + "," + point3D.getY());
//            point3D = a.get(2);
//            System.out.printf("%-50s", point3D.getX() + "," + point3D.getY());
//            point3D = a.get(3);
//            System.out.printf("%-50s", point3D.getX() + "," + point3D.getY());
//            System.out.println();
//        });
//    }

}
