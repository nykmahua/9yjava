package com.vire.code.base.utils;

import com.vire.code.base.entity.Point;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class GeoDistanceUtils {

    private static final double EARTH_RADIUS = 6371.0;

    public static double distance(Point p1,Point p2) {
        double lat1 = Math.toRadians(p1.getLatitude().doubleValue());
        double lat2 = Math.toRadians(p2.getLatitude().doubleValue());
        double dLat = lat2 - lat1;
        double dLon = Math.toRadians(
                p2.getLongitude().doubleValue() - p1.getLongitude().doubleValue()
        );

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(lat1) * Math.cos(lat2)
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.asin(Math.sqrt(a));
        return EARTH_RADIUS * c;
    }

    public static BigDecimal totalDistance(List<Point> points) {
        if (CollUtils.isEmpty(points)) {
            return BigDecimal.ZERO;
        }
        double total = 0.0;

        for (int i = 0; i < points.size() - 1; i++) {
            total += distance(points.get(i),points.get(i + 1));
        }

        return BigDecimal.valueOf(total).setScale(3, RoundingMode.HALF_UP);
    }
}
