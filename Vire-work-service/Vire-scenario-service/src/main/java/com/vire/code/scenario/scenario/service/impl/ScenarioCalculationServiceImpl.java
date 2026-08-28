package com.vire.code.scenario.scenario.service.impl;

import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.service.IScenarioCalculationService;
import com.vire.code.scenario.scenario.utils.EarthPositionCalculateUtil;
import com.vire.code.scenario.scenario.utils.Point3D;
import com.vire.code.utils.BaseUtils;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.rmi.ServerException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author tangfeihong
 * @description:
 * @date 2022/7/21 16:18
 */
@Service
public class ScenarioCalculationServiceImpl implements IScenarioCalculationService {

    // 地球半径
    private static final double R = 6371e3;
    // 180°
    private static final DecimalFormat df = new DecimalFormat("0.000000");

    @Override
    public List<Point3D> getRoundPoint(CircleCalculationForm calculationForm) {
        double longitude = calculationForm.getLongitude();
        double latitude = calculationForm.getLatitude();
        double radius = calculationForm.getRadius() * 1000;
        // radius = 111 * Math.cos(radius);
        int size = calculationForm.getSize();
        double angle = BigDecimal.valueOf(360).divide(BigDecimal.valueOf(size), 4, RoundingMode.HALF_UP).doubleValue();
        List<Point3D> points = new LinkedList<Point3D>();
        for (int i = 0; i <= size; i++) {
            points.add(brokenLine(i * angle, longitude, latitude, radius));
        }
        // 衔接起始点
        points.add(brokenLine(0, longitude, latitude, radius));
        points = points.stream().distinct().collect(Collectors.toList());
        return points;
    }

    @Override
    public List<Point3D> getBrokenLine(LineCalculationForm calculationForm) {
        List<Point3D> resDataList = new ArrayList<Point3D>();
        double latitude = calculationForm.getLatitude();
        double longitude = calculationForm.getLongitude();
        double angle = calculationForm.getAngle();
        int size = calculationForm.getSize();
        double distance = calculationForm.getDistance() * 1000;
        resDataList.add(new Point3D(longitude, latitude, 0.0));
        for (int i = 0; i < size; i++) {
            int listSize = resDataList.size();
            Point3D point3D = resDataList.get(listSize - 1);
            latitude = point3D.getY();
            longitude = point3D.getX();
            Point3D point = brokenLine(angle, longitude, latitude, distance);
            resDataList.add(point);
            resDataList.add(new Point3D(point.getX(), latitude, 0.0));
            i++;
        }
        return resDataList;
    }

    @Override
    public List<Point3D> getReturn(ReturnCalculationForm calculationForm) {
        List<Point3D> resDataList = new ArrayList<>();
        double latitude = calculationForm.getLatitude();
        double longitude = calculationForm.getLongitude();
        double angle = calculationForm.getAngle();
        double distance = calculationForm.getDistance() * 1000;
        List<Point3D> point3DS = returnPoint(angle, longitude, latitude, distance);
        resDataList.addAll(point3DS);
        // 求对角线公式 Math.sqrt(2 * 边长)
        double infoDis = (distance * Math.sqrt(2)) / 4;
        Point3D point = brokenLine(angle + 45, longitude, latitude, infoDis);
        resDataList.addAll(returnPoint(angle, point.getX(), point.getY(), distance / 2));
        return resDataList;
    }

    @Override
    public List<Point3D> getEllipse(EllipseCalculationForm calculationForm) {
        List<Point3D> resDataList = new ArrayList<>();
        // 原点纬度
        double latitude = calculationForm.getLatitude();
        // 原点经度
        double longitude = calculationForm.getLongitude();
        // 角度
        double angle = calculationForm.getAngle();
        // 长轴距离
        double ellipseLong = (calculationForm.getEllipseLong() * 1000) / 2;
        // 短轴距离
        double ellipseShort = calculationForm.getEllipseShort() * 1000;
        // 得到矩形右边中心点
        Point3D pointRight = brokenLine(angle + 90, longitude, latitude, ellipseLong);
        Point3D pointLeft = brokenLine(angle + 270, longitude, latitude, ellipseLong);

//        resDataList.add(brokenLine(angle + 90, pointRight.getX(), pointRight.getY(), ellipseShort));
//        resDataList.add(brokenLine(angle, pointRight.getX(), pointRight.getY(), ellipseShort));
//        resDataList.add(brokenLine(angle, pointLeft.getX(), pointLeft.getY(), ellipseShort));
//        resDataList.add(brokenLine(angle + 270, pointLeft.getX(), pointLeft.getY(), ellipseShort));
//        resDataList.add(brokenLine(angle + 180, pointLeft.getX(), pointLeft.getY(), ellipseShort));
//        resDataList.add(brokenLine(angle + 180, pointRight.getX(), pointRight.getY(), ellipseShort));
//        resDataList.add(brokenLine(angle + 90, pointRight.getX(), pointRight.getY(), ellipseShort));

        resDataList.add(brokenLine(angle + 90, pointRight.getX(), pointRight.getY(), ellipseShort));

        int size = calculationForm.getSize();
        double angleTmp = BigDecimal.valueOf(90).divide(BigDecimal.valueOf(size + 1), 4, RoundingMode.HALF_UP).doubleValue();

        resDataList.add(brokenLine(angle + 90, pointRight.getX(), pointRight.getY(), ellipseShort));
        for (int i = 1; i <= size; i++) {
            resDataList.add(brokenLine(angle + 90 - i * angleTmp, pointRight.getX(), pointRight.getY(), ellipseShort));
        }
        resDataList.add(brokenLine(angle, pointRight.getX(), pointRight.getY(), ellipseShort));

        resDataList.add(brokenLine(angle, pointLeft.getX(), pointLeft.getY(), ellipseShort));
        for (int i = 1; i <= size; i++) {
            resDataList.add(brokenLine(angle + 360 - i * angleTmp, pointLeft.getX(), pointLeft.getY(), ellipseShort));
        }
        resDataList.add(brokenLine(angle + 270, pointLeft.getX(), pointLeft.getY(), ellipseShort));
        for (int i = 1; i <= size; i++) {
            resDataList.add(brokenLine(angle + 270 - i * angleTmp, pointLeft.getX(), pointLeft.getY(), ellipseShort));
        }
        resDataList.add(brokenLine(angle + 180, pointLeft.getX(), pointLeft.getY(), ellipseShort));

        resDataList.add(brokenLine(angle + 180, pointRight.getX(), pointRight.getY(), ellipseShort));
        for (int i = 1; i <= size; i++) {
            resDataList.add(brokenLine(angle + 180 - i * angleTmp, pointRight.getX(), pointRight.getY(), ellipseShort));
        }
        resDataList.add(brokenLine(angle + 90, pointRight.getX(), pointRight.getY(), ellipseShort));

        resDataList = resDataList.stream().distinct().collect(Collectors.toList());

        return resDataList;
    }

    @Override
    public List<Point3D> getTrack(TrackCalculationForm calculationForm) {
        List<Point3D> resDataList = new ArrayList<>();
        // 原点纬度
        double latitude = calculationForm.getLatitude();
        // 原点经度
        double longitude = calculationForm.getLongitude();
        // 角度
        double angle = calculationForm.getAngle();
        // 长轴距离
        double ellipseLong = calculationForm.getEllipseLong() * 1000;
        // 短轴距离
        double ellipseShort = calculationForm.getEllipseShort() * 1000;
        // 得到矩形右边中心点
        Point3D pointRight = brokenLine(angle + 90, longitude, latitude, ellipseLong);
        Point3D pointLeft = brokenLine(angle + 270, longitude, latitude, ellipseLong);

        // 左右两个圆弧各取3个点
        resDataList.add(brokenLine(angle + 90, pointRight.getX(), pointRight.getY(), ellipseShort));

        int size = calculationForm.getSize();
        double angleTmp = BigDecimal.valueOf(90).divide(BigDecimal.valueOf(size + 1), 4, RoundingMode.HALF_UP).doubleValue();

        resDataList.add(brokenLine(angle + 90, pointRight.getX(), pointRight.getY(), ellipseShort));
        for (int i = 1; i <= size; i++) {
            resDataList.add(brokenLine(angle + 90 - i * angleTmp, pointRight.getX(), pointRight.getY(), ellipseShort));
        }
        resDataList.add(brokenLine(angle, pointRight.getX(), pointRight.getY(), ellipseShort));

        resDataList.add(brokenLine(angle, pointLeft.getX(), pointLeft.getY(), ellipseShort));
        for (int i = 1; i <= size; i++) {
            resDataList.add(brokenLine(angle + 360 - i * angleTmp, pointLeft.getX(), pointLeft.getY(), ellipseShort));
        }
        resDataList.add(brokenLine(angle + 270, pointLeft.getX(), pointLeft.getY(), ellipseShort));
        for (int i = 1; i <= size; i++) {
            resDataList.add(brokenLine(angle + 270 - i * angleTmp, pointLeft.getX(), pointLeft.getY(), ellipseShort));
        }
        resDataList.add(brokenLine(angle + 180, pointLeft.getX(), pointLeft.getY(), ellipseShort));

        resDataList.add(brokenLine(angle + 180, pointRight.getX(), pointRight.getY(), ellipseShort));
        for (int i = 1; i <= size; i++) {
            resDataList.add(brokenLine(angle + 180 - i * angleTmp, pointRight.getX(), pointRight.getY(), ellipseShort));
        }
        resDataList.add(brokenLine(angle + 90, pointRight.getX(), pointRight.getY(), ellipseShort));

        return resDataList;
    }

    @SneakyThrows
    @Override
    public List<Point3D> getEight(EightCalculationForm calculationForm) {
        List<Point3D> points = new LinkedList<Point3D>();
        // 原点纬度
        double latitude = calculationForm.getLatitude();
        // 原点经度
        double longitude = calculationForm.getLongitude();
        // 角度
        double angle = calculationForm.getAngle();
        double radius = calculationForm.getRadius() * 1000;
        int size = calculationForm.getSize();

        double perAngle = BigDecimal.valueOf(180).divide(BigDecimal.valueOf(size), 4, RoundingMode.HALF_UP).doubleValue();

        // 左边中心点
        Point3D left = brokenLine(angle + 270, longitude, latitude, radius);
        // 右边中心点
        Point3D right = brokenLine(angle + 90, longitude, latitude, radius);

        points.add(new Point3D(longitude, latitude, 0.0));
        for (int i = 1; i < size; i++) {
            points.add(brokenLine((angle + 0) - (perAngle * i), left.getX(), left.getY(), radius));
        }

        points.add(new Point3D(longitude, latitude, 0.0));

        for (int i = 1; i < size; i++) {
            points.add(brokenLine((angle + 0) + (perAngle * i), right.getX(), right.getY(), radius));
        }

        points.add(new Point3D(longitude, latitude, 0.0));

        return points;
    }

    @SneakyThrows
    @Override
    public List<Point3D> getEightForLc(EightCalculationFormForLc calculationForm) {
        List<Point3D> points = new LinkedList<Point3D>();
        // 原点纬度
        double latitude = calculationForm.getLatitude();
        // 原点经度
        double longitude = calculationForm.getLongitude();
        // 角度
        double angle = calculationForm.getAngle();
        double radius = calculationForm.getRadius() * 1000;
        // 直道长度
        double eightLong = (calculationForm.getEightLong() * 1000) / 2;
        if (radius >= eightLong) {
            throw new ServerException("半径需要小于直道长度");
        }
        int size = calculationForm.getSize();

        double perAngle = BigDecimal.valueOf(180).divide(BigDecimal.valueOf(size), 4, RoundingMode.HALF_UP).doubleValue();

        // 左边中心点
        Point3D left = brokenLine(angle + 270, longitude, latitude, Math.sqrt(Math.pow(eightLong, 2) - Math.pow(radius, 2)));
        // 右边中心点
        Point3D right = brokenLine(angle + 90, longitude, latitude, Math.sqrt(Math.pow(eightLong, 2) - Math.pow(radius, 2)));

        points.add(new Point3D(longitude, latitude, 0.0));
        for (int i = 1; i < size; i++) {
            points.add(brokenLine((angle + 0) - (perAngle * i), left.getX(), left.getY(), radius));
        }

        points.add(new Point3D(longitude, latitude, 0.0));

        for (int i = 1; i < size; i++) {
            points.add(brokenLine((angle + 0) + (perAngle * i), right.getX(), right.getY(), radius));
        }

        points.add(new Point3D(longitude, latitude, 0.0));

        return points;
    }

    @Override
    public List<List<Point3D>> getTranslationLc(TranslationFormForLc calculationForm) {
        List<List<Point3D>> pointsList = new ArrayList<>();

        List<TranslationFormForLc.TranslationLonAndLat> translationLonAndLats = calculationForm.getTranslationLonAndLats();
        for (int i = 0; i < calculationForm.getCount(); i++) {
            List<Point3D> points = new ArrayList<>();
            /*// 获取第一个经纬度
            TranslationFormForLc.TranslationLonAndLat translationLonAndLat = translationLonAndLats.get(0);
            // 获取最后一个经纬度
            TranslationFormForLc.TranslationLonAndLat translationLonAndLatLast = translationLonAndLats.get(translationLonAndLats.size() - 1);
            // 根据两点获取角度
            double calculateAzimuth = EarthPositionCalculateUtil.calculateAzimuth(translationLonAndLat.getLon(), translationLonAndLat.getLat(), translationLonAndLatLast.getLon(), translationLonAndLatLast.getLat());*/
            for (TranslationFormForLc.TranslationLonAndLat lonAndLat : translationLonAndLats) {
                points.add(brokenLine(calculationForm.getAngle(), lonAndLat.getLon(), lonAndLat.getLat(), calculationForm.getDistance()));
            }
            translationLonAndLats.clear();
            for (Point3D point : points) {
                TranslationFormForLc.TranslationLonAndLat lonAndLat = new TranslationFormForLc.TranslationLonAndLat();
                lonAndLat.setLon(point.getX());
                lonAndLat.setLat(point.getY());
                translationLonAndLats.add(lonAndLat);
            }
            pointsList.add(points);
        }
        return pointsList;
    }

    @SneakyThrows
    @Override
    public List<Point3D> getRectangleLc(RectangleFormForLc rectangleFormForLc) {
        List<Point3D> resDataList = new ArrayList<>();
        // 原点纬度
        double latitude = rectangleFormForLc.getLatitude();
        // 原点经度
        double longitude = rectangleFormForLc.getLongitude();
        // 角度
        double angle = rectangleFormForLc.getAngle();
        // 长轴距离
        double rectangleLong = rectangleFormForLc.getRectangleLong() * 1000;
        // 短轴距离
        double rectangleShort = rectangleFormForLc.getRectangle() * 1000;
        // 得到矩形右边中心点
        Point3D pointLeft = new Point3D(longitude, latitude, 0);
        Point3D pointRight = brokenLine(angle + 90, longitude, latitude, rectangleLong);
        Point3D pointRightBottom = brokenLine(angle + 180, pointRight.getX(), pointRight.getY(), rectangleShort);
        Point3D pointLeftBottom = brokenLine(angle + 180, longitude, latitude, rectangleShort);
        Point3D pointLeftTwo = new Point3D(longitude, latitude, 0);
        resDataList.add(pointLeft);
        resDataList.add(pointRight);
        resDataList.add(pointRightBottom);
        resDataList.add(pointLeftBottom);
        resDataList.add(pointLeftTwo);
        return resDataList;
    }

    @Override
    public List<Point3D> getGenerateWave(GenerateWaveForm form) {
        if (form.getPointCount() == null || form.getDistanceM() == null || form.getAmplitudeM() == null) {
            BaseUtils.checkNotNull(null, "必要参数丢失");
        }
        if (form.getInsertCount() < 0) {
            BaseUtils.checkNotNull(null, "插入点数量不能小于0");
        }

        List<Point3D> path = new ArrayList<>();
        if (form.getPointCount() < 2) {
            return path;
        }

        double distanceM = form.getDistanceM() * 1000;
        double amplitudeM = form.getAmplitudeM() * 1000;
        double altitude = form.getAltitude() == null ? 0 : form.getAltitude();
        int stepsPerSegment = form.getInsertCount() + 1;
        int totalSteps = (form.getPointCount() - 1) * stepsPerSegment + 1;

        for (int i = 0; i < totalSteps; i++) {
            double progress = i / (double) (totalSteps - 1);
            double totalDistance = progress * distanceM * (form.getPointCount() - 1);
            double cycleCount = (form.getPointCount() - 1) / 3.0;
            double phase = progress * cycleCount * 2 * Math.PI;
            double offset = amplitudeM * Math.sin(phase);
            double[] center = getNextPosition(form.getLatitude(), form.getLongitude(), form.getAngle(), totalDistance);
            double[] wavePoint = getNextPosition(center[0], center[1], form.getAngle() + 90, offset);
            path.add(new Point3D(wavePoint[1], wavePoint[0], altitude));
        }

        return path;
    }

    @Override
    public List<Point3D> getGenerateSawtooth(GenerateWaveForm form) {
        if (form.getPointCount() == null || form.getDistanceM() == null || form.getAmplitudeM() == null) {
            BaseUtils.checkNotNull(null, "必要参数丢失");
        }

        List<Point3D> path = new ArrayList<>();
        if (form.getPointCount() < 2) {
            return path;
        }

        double distanceM = form.getDistanceM() * 1000;
        double amplitudeM = form.getAmplitudeM() * 1000;
        double altitude = form.getAltitude() == null ? 0 : form.getAltitude();
        double perpendicularHeading = (form.getAngle() - 90 + 360) % 360;
        Point3D currentPoint = new Point3D(form.getLongitude(), form.getLatitude(), altitude);
        path.add(currentPoint);

        for (int i = 1; i < form.getPointCount(); i++) {
            double[] nextPoint = getNextPosition(currentPoint.getY(), currentPoint.getX(), form.getAngle(), distanceM);
            double[] segmentCenter = getNextPosition(currentPoint.getY(), currentPoint.getX(), form.getAngle(), distanceM / 2);
            double[] toothPoint = getNextPosition(segmentCenter[0], segmentCenter[1], perpendicularHeading, amplitudeM);
            path.add(new Point3D(toothPoint[1], toothPoint[0], altitude));
            currentPoint = new Point3D(nextPoint[1], nextPoint[0], altitude);
            path.add(currentPoint);
        }

        return path;
    }

    @Override
    public List<Point3D> getPolyline(PolylineForm form) {
        if (form.getDistance() == null || form.getDistance1() == null || form.getHeading() == null) {
            BaseUtils.checkNotNull(null, "必要参数丢失");
        }

        double firstDistanceM = form.getDistance() * 1000;
        double secondDistanceM = form.getDistance1() * 1000;
        double altitude = form.getAltitude() == null ? 0 : form.getAltitude();
        List<Point3D> path = new ArrayList<>();
        path.add(new Point3D(form.getLongitude(), form.getLatitude(), altitude));

        double[] secondPoint = getNextPosition(form.getLatitude(), form.getLongitude(), form.getAngle(), firstDistanceM);
        path.add(new Point3D(secondPoint[1], secondPoint[0], altitude));

        double secondHeading = (form.getAngle() + form.getHeading()) % 360;
        double[] thirdPoint = getNextPosition(secondPoint[0], secondPoint[1], secondHeading, secondDistanceM);
        path.add(new Point3D(thirdPoint[1], thirdPoint[0], altitude));
        return path;
    }

    public static void main(String[] args) {
//        EightCalculationForm eightCalculationForm = new EightCalculationForm();
//        eightCalculationForm.setLatitude(32.17518);
//        eightCalculationForm.setLongitude(-179.870499);
//        eightCalculationForm.setAngle(0);
//        eightCalculationForm.setRadius(5000);
//        eightCalculationForm.setSize(30);
//        List<Point3D> point3DS = new ScenarioCalculationServiceImpl().getEight(eightCalculationForm);
//        point3DS.forEach(a -> {
//            System.out.printf("%-20s,%-20s\n", a.getX(), a.getY());
//        });
//        System.out.println("");

        Point3D a = EarthPositionCalculateUtil.brokenLine(270, -179, 32, 5000_000);
        System.out.printf("%-20s,%-20s\n", a.getX(), a.getY());
    }

    /**
     * 返回一个正方形四个点集合
     *
     * @param angle
     * @param longitude
     * @param latitude
     * @param distance
     * @return java.util.List<javafx.geometry.Point3D>
     * @author
     * @description:
     * @date 2022/7/26 16:39
     */
    public List<Point3D> returnPoint(double angle, double longitude, double latitude, double distance) {
        List<Point3D> resDataList = new ArrayList<>();
        resDataList.add(new Point3D(longitude, latitude, 0.0));
        Point3D point3D2 = brokenLine(angle + 90, longitude, latitude, distance);
        resDataList.add(point3D2);
        Point3D point3D3 = brokenLine(angle, point3D2.getX(), point3D2.getY(), distance);
        resDataList.add(point3D3);
        Point3D point3D4 = brokenLine(angle + 270, point3D3.getX(), point3D3.getY(), distance);
        resDataList.add(point3D4);
        resDataList.add(new Point3D(longitude, latitude, 0.0));
        return resDataList;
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
    public Point3D brokenLine(double angle, double longitude, double latitude, double distance) {
        return EarthPositionCalculateUtil.brokenLine(angle, longitude, latitude, distance);
    }

    @Override
    public double[] getNextPosition(double lat1, double lng1, double headingDeg, double distanceM) {
        double lat1Rad = Math.toRadians(lat1);
        double lng1Rad = Math.toRadians(lng1);
        double headingRad = Math.toRadians(headingDeg);
        double distanceRatio = distanceM / 6378137.0;

        double lat2Rad = Math.asin(
                Math.sin(lat1Rad) * Math.cos(distanceRatio)
                        + Math.cos(lat1Rad) * Math.sin(distanceRatio) * Math.cos(headingRad));
        double lng2Rad = lng1Rad + Math.atan2(
                Math.sin(headingRad) * Math.sin(distanceRatio) * Math.cos(lat1Rad),
                Math.cos(distanceRatio) - Math.sin(lat1Rad) * Math.sin(lat2Rad));
        lng2Rad = (lng2Rad + 3 * Math.PI) % (2 * Math.PI) - Math.PI;

        return new double[]{Math.toDegrees(lat2Rad), Math.toDegrees(lng2Rad)};
    }

}
