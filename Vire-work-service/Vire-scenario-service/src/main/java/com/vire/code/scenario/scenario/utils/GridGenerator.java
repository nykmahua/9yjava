package com.vire.code.scenario.scenario.utils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class GridGenerator {

    public enum Align {
        NORTH,      // 按正北/正东方向切格
        POLYGON     // 沿四边形最长边方向切格
    }

    public enum Mode {
        INTERSECTS,     // 网格与四边形有交集
        UPPER_LEFT_IN,  // 网格左上角在四边形内/边界上
        BBOX,           // 返回外接矩形内全部网格
        FULLY_INSIDE    // 网格完整落在四边形内
    }

    public static final class LatLon {
        public final double lat;
        public final double lon;

        public LatLon(double lat, double lon) {
            this.lat = lat;
            this.lon = lon;
        }

        @Override
        public String toString() {
            return String.format(Locale.US, "(%.8f, %.8f)", lat, lon);
        }
    }

    private static final class XY {
        final double x;
        final double y;

        XY(double x, double y) {
            this.x = x;
            this.y = y;
        }
    }

    private static final class Ecef {
        final double x;
        final double y;
        final double z;

        Ecef(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    private static final class LocalEnuFrame {
        final double lat0Rad;
        final double lon0Rad;
        final double sinLat0;
        final double cosLat0;
        final double sinLon0;
        final double cosLon0;
        final Ecef origin;

        LocalEnuFrame(List<LatLon> points) {
            double lat0 = 0.0;
            double lon0 = 0.0;
            for (LatLon p : points) {
                lat0 += p.lat;
                lon0 += p.lon;
            }
            lat0 /= points.size();
            lon0 /= points.size();

            this.lat0Rad = Math.toRadians(lat0);
            this.lon0Rad = Math.toRadians(lon0);
            this.sinLat0 = Math.sin(lat0Rad);
            this.cosLat0 = Math.cos(lat0Rad);
            this.sinLon0 = Math.sin(lon0Rad);
            this.cosLon0 = Math.cos(lon0Rad);
            this.origin = geodeticToEcef(lat0Rad, lon0Rad, 0.0);
        }

        XY toEnu(LatLon p) {
            Ecef ecef = geodeticToEcef(Math.toRadians(p.lat), Math.toRadians(p.lon), 0.0);
            double dx = ecef.x - origin.x;
            double dy = ecef.y - origin.y;
            double dz = ecef.z - origin.z;

            double east = -sinLon0 * dx + cosLon0 * dy;
            double north = -sinLat0 * cosLon0 * dx - sinLat0 * sinLon0 * dy + cosLat0 * dz;
            return new XY(east, north);
        }

        LatLon toLatLon(XY enu) {
            double e = enu.x;
            double n = enu.y;
            double u = 0.0;

            double dx = -sinLon0 * e - sinLat0 * cosLon0 * n + cosLat0 * cosLon0 * u;
            double dy = cosLon0 * e - sinLat0 * sinLon0 * n + cosLat0 * sinLon0 * u;
            double dz = cosLat0 * n + sinLat0 * u;

            Ecef ecef = new Ecef(origin.x + dx, origin.y + dy, origin.z + dz);
            return ecefToGeodetic(ecef);
        }
    }

    private static final class Frame2D {
        final XY origin;
        final XY ux;
        final XY uy;

        Frame2D(XY origin, XY ux, XY uy) {
            this.origin = origin;
            this.ux = ux;
            this.uy = uy;
        }

        XY toFrame(XY p) {
            double rx = p.x - origin.x;
            double ry = p.y - origin.y;
            return new XY(rx * ux.x + ry * ux.y, rx * uy.x + ry * uy.y);
        }

        XY fromFrame(XY p) {
            return new XY(
                    origin.x + ux.x * p.x + uy.x * p.y,
                    origin.y + ux.y * p.x + uy.y * p.y
            );
        }
    }

    public static final class GenerateResult {
        public final int cols;
        public final int rows;
        public final List<LatLon> points;

        GenerateResult(int cols, int rows, List<LatLon> points) {
            this.cols = cols;
            this.rows = rows;
            this.points = points;
        }
    }

    private static final double WGS84_A = 6378137.0;
    private static final double WGS84_F = 1.0 / 298.257223563;
    private static final double WGS84_E2 = WGS84_F * (2.0 - WGS84_F);
    private static final double WGS84_B = WGS84_A * (1.0 - WGS84_F);
    private static final double WGS84_EP2 = (WGS84_A * WGS84_A - WGS84_B * WGS84_B) / (WGS84_B * WGS84_B);
    private static final double EPS = 1e-8;

    public static GenerateResult gridUpperLeftCorners(
            List<LatLon> points,
            double gridSizeMeters,
            Align align,
            Mode mode
    ) {
        if (points == null || points.size() != 4) {
            throw new IllegalArgumentException("必须传入 4 个点");
        }
        if (gridSizeMeters <= 0) {
            throw new IllegalArgumentException("gridSizeMeters 必须大于 0");
        }

        LocalEnuFrame enuFrame = new LocalEnuFrame(points);

        List<XY> polygonEnu = new ArrayList<>();
        for (LatLon p : points) {
            polygonEnu.add(enuFrame.toEnu(p));
        }

        polygonEnu = sortConvexPolygon(polygonEnu);
        if (Math.abs(polygonArea(polygonEnu)) < EPS) {
            throw new IllegalArgumentException("四个点无法构成有效区域");
        }
        if (!isConvex(polygonEnu)) {
            throw new IllegalArgumentException("当前实现要求 4 个点构成凸四边形");
        }

        Frame2D gridFrame = buildGridFrame(polygonEnu, align);

        List<XY> polygon = new ArrayList<>();
        for (XY p : polygonEnu) {
            polygon.add(gridFrame.toFrame(p));
        }

        double minX = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY;
        double minY = Double.POSITIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;
        for (XY p : polygon) {
            minX = Math.min(minX, p.x);
            maxX = Math.max(maxX, p.x);
            minY = Math.min(minY, p.y);
            maxY = Math.max(maxY, p.y);
        }

        int cols = (int) Math.ceil((maxX - minX) / gridSizeMeters);
        int rows = (int) Math.ceil((maxY - minY) / gridSizeMeters);

        List<LatLon> result = new ArrayList<>();

        for (int r = 0; r < rows; r++) {
            double yTop = maxY - r * gridSizeMeters;

            for (int c = 0; c < cols; c++) {
                double xLeft = minX + c * gridSizeMeters;
                double xRight = xLeft + gridSizeMeters;
                double yBottom = yTop - gridSizeMeters;

                boolean keep;
                switch (mode) {
                    case BBOX:
                        keep = true;
                        break;
                    case UPPER_LEFT_IN:
                        keep = pointInPolygonInclusive(xLeft, yTop, polygon);
                        break;
                    case FULLY_INSIDE:
                        keep = rectFullyInsideConvexPolygonInclusive(xLeft, yBottom, xRight, yTop, polygon);
                        break;
                    case INTERSECTS:
                    default:
                        keep = rectIntersectsPolygonInclusive(xLeft, yBottom, xRight, yTop, polygon);
                        break;
                }

                if (keep) {
                    XY upperLeftInGridFrame = new XY(xLeft, yTop);
                    XY upperLeftEnu = gridFrame.fromFrame(upperLeftInGridFrame);
                    result.add(enuFrame.toLatLon(upperLeftEnu));
                }
            }
        }

        return new GenerateResult(cols, rows, result);
    }

    public static double getDistance(double lat1, double lon1, double h1,
                                     double lat2, double lon2, double h2) {
        Ecef p1 = geodeticToEcef(Math.toRadians(lat1), Math.toRadians(lon1), h1);
        Ecef p2 = geodeticToEcef(Math.toRadians(lat2), Math.toRadians(lon2), h2);

        double dx = p1.x - p2.x;
        double dy = p1.y - p2.y;
        double dz = p1.z - p2.z;

        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    private static Frame2D buildGridFrame(List<XY> polygon, Align align) {
        double ox = 0.0;
        double oy = 0.0;
        for (XY p : polygon) {
            ox += p.x;
            oy += p.y;
        }
        ox /= polygon.size();
        oy /= polygon.size();
        XY origin = new XY(ox, oy);

        if (align == Align.NORTH) {
            return new Frame2D(origin, new XY(1.0, 0.0), new XY(0.0, 1.0));
        }

        double bestLen = -1.0;
        XY bestDir = null;
        int n = polygon.size();
        for (int i = 0; i < n; i++) {
            XY a = polygon.get(i);
            XY b = polygon.get((i + 1) % n);
            double dx = b.x - a.x;
            double dy = b.y - a.y;
            double len = Math.hypot(dx, dy);
            if (len > bestLen) {
                bestLen = len;
                bestDir = new XY(dx / len, dy / len);
            }
        }

        XY ux = bestDir;
        XY uy = new XY(-ux.y, ux.x);

        // 尽量让“上方”接近正北，方便理解左上角
        if (uy.y < 0) {
            ux = new XY(-ux.x, -ux.y);
            uy = new XY(-uy.x, -uy.y);
        }

        return new Frame2D(origin, ux, uy);
    }

    private static boolean rectIntersectsPolygonInclusive(
            double left,
            double bottom,
            double right,
            double top,
            List<XY> poly
    ) {
        // 1) 多边形顶点落在矩形内
        for (XY p : poly) {
            if (pointInRectInclusive(p.x, p.y, left, bottom, right, top)) {
                return true;
            }
        }

        // 2) 矩形角点落在多边形内
        XY[] rect = rectCorners(left, bottom, right, top);
        for (XY p : rect) {
            if (pointInPolygonInclusive(p.x, p.y, poly)) {
                return true;
            }
        }

        // 3) 多边形边与矩形边相交或相切
        int n = poly.size();
        for (int i = 0; i < n; i++) {
            XY a = poly.get(i);
            XY b = poly.get((i + 1) % n);
            for (int j = 0; j < 4; j++) {
                XY c = rect[j];
                XY d = rect[(j + 1) % 4];
                if (segmentsIntersectInclusive(a, b, c, d)) {
                    return true;
                }
            }
        }

        return false;
    }

    private static boolean rectFullyInsideConvexPolygonInclusive(
            double left,
            double bottom,
            double right,
            double top,
            List<XY> poly
    ) {
        XY[] rect = rectCorners(left, bottom, right, top);
        for (XY p : rect) {
            if (!pointInPolygonInclusive(p.x, p.y, poly)) {
                return false;
            }
        }
        return true;
    }

    private static XY[] rectCorners(double left, double bottom, double right, double top) {
        return new XY[]{
                new XY(left, top),
                new XY(right, top),
                new XY(right, bottom),
                new XY(left, bottom)
        };
    }

    private static boolean pointInRectInclusive(double x, double y, double left, double bottom, double right, double top) {
        return x >= left - EPS && x <= right + EPS && y >= bottom - EPS && y <= top + EPS;
    }

    private static boolean pointInPolygonInclusive(double x, double y, List<XY> poly) {
        int n = poly.size();

        for (int i = 0; i < n; i++) {
            XY a = poly.get(i);
            XY b = poly.get((i + 1) % n);
            if (pointOnSegment(x, y, a.x, a.y, b.x, b.y)) {
                return true;
            }
        }

        boolean inside = false;
        for (int i = 0, j = n - 1; i < n; j = i++) {
            double xi = poly.get(i).x;
            double yi = poly.get(i).y;
            double xj = poly.get(j).x;
            double yj = poly.get(j).y;

            boolean cross = ((yi > y) != (yj > y))
                    && (x < (xj - xi) * (y - yi) / (yj - yi) + xi);
            if (cross) {
                inside = !inside;
            }
        }
        return inside;
    }

    private static boolean pointOnSegment(double px, double py, double ax, double ay, double bx, double by) {
        double cross = (bx - ax) * (py - ay) - (by - ay) * (px - ax);
        if (Math.abs(cross) > EPS * Math.max(1.0, Math.hypot(bx - ax, by - ay))) {
            return false;
        }
        double dot = (px - ax) * (px - bx) + (py - ay) * (py - by);
        return dot <= EPS;
    }

    private static boolean segmentsIntersectInclusive(XY a, XY b, XY c, XY d) {
        double o1 = cross(a, b, c);
        double o2 = cross(a, b, d);
        double o3 = cross(c, d, a);
        double o4 = cross(c, d, b);

        int s1 = sign(o1);
        int s2 = sign(o2);
        int s3 = sign(o3);
        int s4 = sign(o4);

        if (s1 == 0 && pointOnSegment(c.x, c.y, a.x, a.y, b.x, b.y)) return true;
        if (s2 == 0 && pointOnSegment(d.x, d.y, a.x, a.y, b.x, b.y)) return true;
        if (s3 == 0 && pointOnSegment(a.x, a.y, c.x, c.y, d.x, d.y)) return true;
        if (s4 == 0 && pointOnSegment(b.x, b.y, c.x, c.y, d.x, d.y)) return true;

        return s1 * s2 < 0 && s3 * s4 < 0;
    }

    private static double cross(XY a, XY b, XY c) {
        return (b.x - a.x) * (c.y - a.y) - (b.y - a.y) * (c.x - a.x);
    }

    private static int sign(double v) {
        if (v > EPS) return 1;
        if (v < -EPS) return -1;
        return 0;
    }

    private static List<XY> sortConvexPolygon(List<XY> points) {
        double cx = 0.0;
        double cy = 0.0;
        for (XY p : points) {
            cx += p.x;
            cy += p.y;
        }
        cx /= points.size();
        cy /= points.size();

        List<XY> sorted = new ArrayList<>(points);
        final double ccx = cx;
        final double ccy = cy;
        sorted.sort(Comparator.comparingDouble(p -> Math.atan2(p.y - ccy, p.x - ccx)));
        return sorted;
    }

    private static boolean isConvex(List<XY> poly) {
        int n = poly.size();
        int dir = 0;
        for (int i = 0; i < n; i++) {
            XY a = poly.get(i);
            XY b = poly.get((i + 1) % n);
            XY c = poly.get((i + 2) % n);
            int s = sign(cross(a, b, c));
            if (s == 0) {
                continue;
            }
            if (dir == 0) {
                dir = s;
            } else if (dir != s) {
                return false;
            }
        }
        return dir != 0;
    }

    private static double polygonArea(List<XY> poly) {
        double sum = 0.0;
        int n = poly.size();
        for (int i = 0; i < n; i++) {
            XY a = poly.get(i);
            XY b = poly.get((i + 1) % n);
            sum += a.x * b.y - b.x * a.y;
        }
        return sum / 2.0;
    }

    private static Ecef geodeticToEcef(double latRad, double lonRad, double height) {
        double sinLat = Math.sin(latRad);
        double cosLat = Math.cos(latRad);
        double sinLon = Math.sin(lonRad);
        double cosLon = Math.cos(lonRad);

        double n = WGS84_A / Math.sqrt(1.0 - WGS84_E2 * sinLat * sinLat);
        double x = (n + height) * cosLat * cosLon;
        double y = (n + height) * cosLat * sinLon;
        double z = (n * (1.0 - WGS84_E2) + height) * sinLat;
        return new Ecef(x, y, z);
    }

    private static LatLon ecefToGeodetic(Ecef ecef) {
        double p = Math.hypot(ecef.x, ecef.y);
        double theta = Math.atan2(ecef.z * WGS84_A, p * WGS84_B);
        double sinTheta = Math.sin(theta);
        double cosTheta = Math.cos(theta);

        double lon = Math.atan2(ecef.y, ecef.x);
        double lat = Math.atan2(
                ecef.z + WGS84_EP2 * WGS84_B * sinTheta * sinTheta * sinTheta,
                p - WGS84_E2 * WGS84_A * cosTheta * cosTheta * cosTheta
        );

        return new LatLon(Math.toDegrees(lat), Math.toDegrees(lon));
    }

    public static void main(String[] args) {
        List<LatLon> points = new ArrayList<>();
        points.add(new LatLon(31.2304, 121.4737));
        points.add(new LatLon(31.2290, 121.4830));
        points.add(new LatLon(31.2205, 121.4810));
        points.add(new LatLon(31.2218, 121.4720));

        List<LatLon> corners = gridUpperLeftCorners(
                points,
                200.0,
                Align.NORTH,
                Mode.INTERSECTS
        ).points;

        for (int i = 0; i < Math.min(10, corners.size()); i++) {
            System.out.println(corners.get(i));
        }
        System.out.println("总数: " + corners.size());
    }
}