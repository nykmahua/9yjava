package com.vire.code.scenario.scenario.service;

import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.utils.Point3D;

import java.util.List;

/**
 * @author
 * @description:
 * @date 2022/7/21 16:17
 */
public interface IScenarioCalculationService {

    /**
     * 根据中心点和半径以及角度生成圆的坐标
     *
     * @param calculationForm
     * @return java.util.List
     * @author
     * @description:
     * @date 2022/7/21 16:19
     */
    List<Point3D> getRoundPoint(CircleCalculationForm calculationForm);

    /**
     * 根据一点的坐标得到折线点的集合
     *
     * @param calculationForm
     * @return java.util.List
     * @author
     * @description:
     * @date 2022/7/26 15:49
     */
    List<Point3D> getBrokenLine(LineCalculationForm calculationForm);

    /**
     * 根据一点的坐标得到回字形点的集合
     *
     * @param calculationForm
     * @return java.util.List
     * @author vire
     * @description:
     * @date 2022/7/26 16:36
     */
    List<Point3D> getReturn(ReturnCalculationForm calculationForm);

    /**
     * 根据一点的坐标得到椭圆形点的集合
     *
     * @param calculationForm
     * @return java.util.List
     * @author
     * @description:
     * @date 2022/7/27 10:08
     */
    List<Point3D> getEllipse(EllipseCalculationForm calculationForm);

    /**
     * 根据一点的坐标得到椭圆形点的集合
     *
     * @param calculationForm
     * @return java.util.List
     * @author
     * @description:
     * @date 2022/7/27 10:08
     */
    List<Point3D> getTrack(TrackCalculationForm calculationForm);

    /**
     * 根据一点的坐标得到八字形点的集合
     *
     * @param calculationForm
     * @return java.util.List
     * @author
     * @description:
     * @date 2022/7/27 17:16
     */
    List<Point3D> getEight(EightCalculationForm calculationForm);

    List<Point3D> getEightForLc(EightCalculationFormForLc calculationForm);

    List<List<Point3D>> getTranslationLc(TranslationFormForLc calculationForm);

    List<Point3D> getRectangleLc(RectangleFormForLc rectangleFormForLc);

    /**
     * 生成曲线路径。
     */
    List<Point3D> getGenerateWave(GenerateWaveForm form);

    /**
     * 生成梳形路径。
     */
    List<Point3D> getGenerateSawtooth(GenerateWaveForm form);

    /**
     * 根据平台经纬度、朝向和两段距离生成折线路径。
     */
    List<Point3D> getPolyline(PolylineForm polylineForm);

    /**
     * 根据起点、方位角和距离计算下一个经纬度。
     */
    double[] getNextPosition(double lat1, double lng1, double headingDeg, double distanceM);
}
