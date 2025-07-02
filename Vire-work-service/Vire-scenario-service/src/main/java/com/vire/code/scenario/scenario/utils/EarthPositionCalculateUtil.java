package com.vire.code.scenario.scenario.utils;

import javafx.geometry.Point3D;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class EarthPositionCalculateUtil {

    // 地球半径
    private static final double R = 6371e3;

    public static List<List<Point3D>> pointListByGrid(double longitude, double latitude, double distance, int xCount, int yCount) {
        List<List<Point3D>> result = new ArrayList<>();

        Point3D[][] point3DS = new Point3D[xCount + 1][yCount + 1];

        for (int j = 0; j < yCount; j++) {
            for (int i = 0; i < xCount; i++) {
                // x 坐标 y 坐标
                // 左上角点
                Point3D point1;
                if (Objects.nonNull(getFromCache(i, j, point3DS))) {
                    point1 = getFromCache(i, j, point3DS);
                } else {
                    point1 = brokenLine(90, longitude, latitude, i * distance);
                    point1 = brokenLine(180, point1.getX(), point1.getY(), j * distance);
                }
                cache(i, j, point1, point3DS);

                // 右上角点
                Point3D point2 = Objects.nonNull(getFromCache(i + 1, j, point3DS)) ? getFromCache(i + 1, j, point3DS) : brokenLine(90, point1.getX(), point1.getY(), distance);
                cache(i + 1, j, point2, point3DS);

                // 右下角点
                Point3D point3 = Objects.nonNull(getFromCache(i + 1, j + 1, point3DS)) ? getFromCache(i + 1, j + 1, point3DS) : brokenLine(180, point2.getX(), point2.getY(), distance);
                cache(i + 1, j + 1, point3, point3DS);

                // 左下角点
                Point3D point4 = Objects.nonNull(getFromCache(i, j + 1, point3DS)) ? getFromCache(i, j + 1, point3DS) : brokenLine(-90, point3.getX(), point3.getY(), distance);
                cache(i, j + 1, point4, point3DS);

                result.add(Arrays.asList(point1, point2, point3, point4));
            }
        }
        return result;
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

    /**
     * 经纬度转度分秒
     * @param decimalDegrees
     * @return
     */
    public static String decimalToDms(double decimalDegrees) {
        int sign = (decimalDegrees < 0) ? -1 :1;
        double abs = Math.abs(decimalDegrees);
        int degrees = (int) abs;
        double fractional = abs - degrees;
        int minutes = (int)(fractional * 60);
        double seconds = (fractional * 60 - minutes) * 60;
        return String.format("%s%d:%d:%.4f", sign < 0 ? "-" : "", degrees, minutes, seconds);
    }

    /**
     * 度分秒转经纬度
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

    public static void main(String[] args) {
        List<List<Point3D>> point3DS = pointListByGrid(0, 0, 800_000, 4, 3);
        point3DS.forEach(a -> {
            Point3D point3D = a.get(0);
            System.out.printf("%-50s", point3D.getX() + "," + point3D.getY());
            point3D = a.get(1);
            System.out.printf("%-50s", point3D.getX() + "," + point3D.getY());
            point3D = a.get(2);
            System.out.printf("%-50s", point3D.getX() + "," + point3D.getY());
            point3D = a.get(3);
            System.out.printf("%-50s", point3D.getX() + "," + point3D.getY());
            System.out.println();
        });
    }
}
