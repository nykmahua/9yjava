package com.vire.code.scenario.scenario.service;

import com.vire.code.scenario.scenario.entity.form.*;
import javafx.geometry.Point3D;

import java.util.List;

/**
 *
 * @author
 * @description:
 * @date 2022/7/21 16:17
 */
public interface IScenarioCalculationService {

	/**
	 * 根据中心点和半径以及角度生成圆的坐标
	 * @author
	 * @description:
	 * @date 2022/7/21 16:19
	 * @param calculationForm
	 * @return java.util.List
	 */
	List<Point3D> getRoundPoint(CircleCalculationForm calculationForm);

	/**
	 * 根据一点的坐标得到折线点的集合
	 * @author
	 * @description:
	 * @date 2022/7/26 15:49
	 * @param calculationForm
	 * @return java.util.List
	 */
	List<Point3D> getBrokenLine(LineCalculationForm calculationForm);

	/**
	 * 根据一点的坐标得到回字形点的集合
	 * @author vire
	 * @description: 
	 * @date 2022/7/26 16:36
	 * @param calculationForm 
	 * @return java.util.List
	 */
	List<Point3D> getReturn(ReturnCalculationForm calculationForm);

	/**
	 * 根据一点的坐标得到椭圆形点的集合
	 * @author
	 * @description: 
	 * @date 2022/7/27 10:08
	 * @param calculationForm 
	 * @return java.util.List
	 */
	List<Point3D> getEllipse(EllipseCalculationForm calculationForm);

	/**
	 * 根据一点的坐标得到椭圆形点的集合
	 * @author
	 * @description:
	 * @date 2022/7/27 10:08
	 * @param calculationForm
	 * @return java.util.List
	 */
	List<Point3D> getTrack(TrackCalculationForm calculationForm);

	/**
	 * 根据一点的坐标得到八字形点的集合
	 * @author
	 * @description:
	 * @date 2022/7/27 17:16
	 * @param calculationForm
	 * @return java.util.List
	 */
	List<Point3D> getEight(EightCalculationForm calculationForm);

	List<Point3D> getEightForLc(EightCalculationFormForLc calculationForm);

	List<List<Point3D>> getTranslationLc(TranslationFormForLc calculationForm);

	List<Point3D> getRectangleLc(RectangleFormForLc rectangleFormForLc);
}
