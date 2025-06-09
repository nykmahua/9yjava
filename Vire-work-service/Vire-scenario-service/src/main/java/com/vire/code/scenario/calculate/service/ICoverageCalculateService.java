package com.vire.code.scenario.calculate.service;

import com.vire.code.base.feign.entity.form.*;
import com.vire.code.base.feign.entity.form.coverage.AreaLineCalcData;
import com.vire.code.base.feign.entity.vo.*;
import com.vire.code.base.feign.entity.vo.prop.ModelDataVo;
import com.vire.code.base.feign.entity.vo.through.ThroughCalVo;
import com.vire.code.base.feign.entity.vo.track.TrackVo;
import com.vire.code.scenario.calculate.entity.form.coverage.AreaLineCalcForm;
import com.vire.code.scenario.calculate.entity.form.coverage.CalcAreaStForm;
import com.vire.code.scenario.calculate.entity.form.track.TrackDataForm;

import java.util.List;
import java.util.UUID;

/**
 * @author vire
 * @date 2022/7/19 9:06
 */
public interface ICoverageCalculateService {


	/**
	 * 通过轨迹获取拆分轨迹点，仅支持自定义轨迹点
	 *
	 * @param trackDataForm 轨迹拆分参数
	 * @return java.util.List<com.vire.code.entity.vo.track.TrackVo>
	 * @author vire
	 * @date 2022/7/20 16:19
	 */
	TrackVo calculatePlatActorCalc(TrackDataForm trackDataForm);

	/**
	 * 计算
	 *
	 * @param calcAreaStForm 计算参数
	 * @return com.vire.code.entity.vo.AreaCalcOutVo
	 * @author vire
	 * @date 2022/7/19 10:46
	 */
	AreaCalcOutVo calculateAreaCalc(CalcAreaStForm calcAreaStForm);


	/**
	 * 高程同源 新接口
	 *
	 * @param calcAreaStForm 计算参数
	 * @return com.vire.code.entity.vo.AreaCalcOutVo
	 * @author vire
	 * @date 2022/7/19 10:46
	 */
	AreaCalcLineOutVo calculateAreaLineCalc(AreaLineCalcForm calcAreaStForm);

	AreaCalcLineOutVo areaCalculateAreaLineCalc(AreaLineCalcData areaLineCalcData);


	/**
	 * 根据平台信息获取传播模型信息
	 *
	 * @param actorType satellite :   卫星类
	 *                  basestation : 基站类
	 *                  microwave :   微波类
	 *                  move :        移动类
	 *                  radar :       雷达类
	 * @return com.vire.code.entity.vo.prop.ModelDataVo
	 * @author vire
	 * @date 2022/8/24 11:35
	 */
	ModelDataVo getPropModel(String actorType);

	/**
	 * 将计算结果进行异步处理，写入缓存
	 *
	 * @param calcAreaStForm
	 * @return java.util.UUID
	 * @author vire
	 * @description:
	 * @date 2022/11/1 10:40
	 */
	public UUID saveCalculateData(CalcAreaStForm calcAreaStForm);

	/**
	 * 通过UUID查询缓存的数据结果
	 *
	 * @param uuid
	 * @return com.vire.code.entity.vo.AreaCalcOutVo
	 * @author vire
	 * @description:
	 * @date 2022/11/1 10:40
	 */
	public AreaCalcOutVo getByUUID(UUID uuid);

	/**
	 * 高程同源计算结果数据异步处理
	 *
	 * @param areaLineCalcForm
	 * @return java.util.UUID
	 * @author tangfeihong
	 * @description:
	 * @date 2022/11/1 17:17
	 */
	public UUID saveCalculateLineData(AreaLineCalcForm areaLineCalcForm);

	/**
	 * 通过UUID查询缓存的高程同源计算数据结果
	 *
	 * @param uuid
	 * @return com.vire.code.entity.vo.AreaCalcLineOutVo
	 * @author tangfeihong
	 * @description:
	 * @date 2022/11/1 17:18
	 */
	public AreaCalcLineOutVo getDataByUUID(UUID uuid);

	/**
	 * 最大通信范围计算
	 * @author tangfh
	 * @date 2023/11/13 17:09
	 * @param requestMsgRadiusInput
	 * @return com.vire.code.entity.vo.RadiusOutput
	 */
	RadiusOutputVO radiusCalc(RequestMsgRadiusInput requestMsgRadiusInput);

	/**
	 * 卫星通视计算[覆盖]
	 * @author tangfh
	 * @date 2023/11/13 17:09
	 * @param visibilityCalcTypeInput
	 * @return com.vire.code.entity.vo.through.ThroughCalVo
	 */
	ThroughCalVo calculateThrough(requestMsgVisibilityCalcTypeInput visibilityCalcTypeInput);

	/**
	 * 通视包络计算
	 * @author wuql
	 * @description:
	 * @date 2023/12/15 10:00
	 * @param visibilityCalcByAngleInput
	 * @return com.vire.code.entity.vo.through.ThroughCalVo
	 */
	ThroughCalVo calculateThroughByAngle(requestMsgVisibilityCalcByAngleInput visibilityCalcByAngleInput);
	/**
	 * 传播模型详细匹配(考虑频率，距离等参数)
	 * @author wuql
	 * @description:
	 * @date 2024/1/3 17:48
	 * @param requestMsgALL
	 * @return com.vire.code.entity.vo.MatchOutputVO
	 */
	MatchOutputVO calculateAll(RequestMsgALL requestMsgALL);
	/**
	 * 传播模型匹配(只考虑平台类型)
	 * @author wuql
	 * @description:
	 * @date 2024/1/3 17:48
	 * @param requestMsg
	 * @return com.vire.code.entity.vo.MatchOutputVO
	 */
	MatchOutputVO calculate(RequestMsg requestMsg);
	/**
	 * 包络融合计算
	 * @author wuql
	 * @description:
	 * @date 2024/1/26 11:43
	 * @param visibilityCalcByAngleInputs
	 * @return com.vire.code.entity.vo.through.ThroughCalVo
	 */
	ThroughCalVo calculateThroughMerge(requestMsgVisibilityCalcByAngleInput visibilityCalcByAngleInputs);
	/**
	 * 侦察计算
	 * @author wuql
	 * @description:
	 * @date 2024/2/17 14:12
	 * @param requestMsgScoutInput
	 * @return com.vire.code.entity.vo.ScoutOutputVO
	 */
	ScoutOutputVO calculateScout(RequestMsgScoutInput requestMsgScoutInput);

	/**
	 * 下载天线
	 * @author wuql
	 * @description:
	 * @date 2024/3/22 16:04
	 * @param requestMsgAntDown
	 * @return void
	 */
	void sendAntUrl(RequestMsgAntDown requestMsgAntDown);

	List<CommunAreaOutputVo> communAreaCalc(RequestMsgRadiusInput requestMsgRadiusInput);
}
