package com.vire.code.scenario.calculate.controller;

import com.vire.code.base.feign.entity.form.*;
import com.vire.code.base.feign.entity.form.coverage.AreaLineCalcData;
import com.vire.code.base.feign.entity.vo.*;
import com.vire.code.base.feign.entity.vo.prop.ModelDataVo;
import com.vire.code.base.feign.entity.vo.through.ThroughCalVo;
import com.vire.code.base.feign.entity.vo.track.TrackVo;
import com.vire.code.entity.vo.*;
import com.vire.code.scenario.calculate.entity.form.coverage.AreaLineCalcForm;
import com.vire.code.scenario.calculate.entity.form.coverage.CalcAreaStForm;
import com.vire.code.scenario.calculate.entity.form.track.TrackDataForm;
import com.vire.code.scenario.calculate.service.ICoverageCalculateService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * 覆盖范围分析计算接口
 *
 * @author vire
 * @date 2022/6/24 9:10
 */
@Api(value = "覆盖范围分析计算接口", tags = "覆盖范围分析计算接口")
@RestController
@RequestMapping("/coverage/calculate")
public class CoverageCalculateController {

	@Autowired
	private ICoverageCalculateService coverageCalculateService;

	/**
	 * 根据平台轨迹获取轨迹点信息
	 *
	 * @param trackDataForm
	 * @return
	 */
	@ApiOperation(value = "根据平台轨迹获取轨迹点信息", notes = "根据平台轨迹获取轨迹点信息")
	@ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
	@PostMapping("/track")
	public Result<TrackVo> calculatePlatActorCalc(@RequestBody TrackDataForm trackDataForm) {
		return Result.success(coverageCalculateService.calculatePlatActorCalc(trackDataForm));
	}

	/**
	 * 覆盖范围分析计算接口
	 *
	 * @param calcAreaStForm
	 * @return
	 */
	@ApiOperation(value = "覆盖范围分析计算接口", notes = "覆盖范围分析计算接口")
	@ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
	@PostMapping("/area")
	public Result<AreaCalcOutVo> calculateAreaCalc(@RequestBody CalcAreaStForm calcAreaStForm) {
		return Result.success(coverageCalculateService.calculateAreaCalc(calcAreaStForm));
	}

	/**
	 * 覆盖范围分析计算接口
	 *
	 * @param areaLineCalcForm
	 * @return
	 */
	@ApiOperation(value = "高程同源新算法 覆盖范围分析计算接口", notes = "覆盖范围分析计算接口")
	@ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
	@PostMapping("/area/line")
	public Result<AreaCalcLineOutVo> calculateAreaLineCalc(@RequestBody AreaLineCalcForm areaLineCalcForm) {
		return Result.success(coverageCalculateService.calculateAreaLineCalc(areaLineCalcForm));
	}

	/**
	 * 覆盖范围分析计算接口
	 *
	 * @param areaLineCalcData
	 * @return
	 */
	@ApiOperation(value = "高程同源新算法 覆盖范围分析计算接口", notes = "覆盖范围分析计算接口")
	@ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
	@PostMapping("/area/calculateAreaLineCalc")
	public Result<AreaCalcLineOutVo> areaCalculateAreaLineCalc(@RequestBody AreaLineCalcData areaLineCalcData) {
		return Result.success(coverageCalculateService.areaCalculateAreaLineCalc(areaLineCalcData));
	}

	/**
	 * 覆盖范围分析获取传播模型信息
	 *
	 * @param actorType
	 * @return
	 */
	@ApiOperation(value = "覆盖范围分析获取传播模型信息", notes = "覆盖范围分析获取传播模型信息")
	@ApiImplicitParam(required = true, name = "actorType", value = "satellite :   卫星类\n" +
			"\tbasestation : 基站类\n" +
			"\tmicrowave :   微波类\n" +
			"  move :        移动类\n" +
			"  radar :       雷达类", dataType = "Long")
	@ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
	@PostMapping("/prop/model/{actorType}")
	public Result<ModelDataVo> getPropModel(@PathVariable String actorType) {
		return Result.success(coverageCalculateService.getPropModel(actorType));
	}

	/**
	 * 覆盖范围分析异步处理接口
	 *
	 * @param calcAreaStForm
	 * @return
	 */
	@ApiOperation(value = "覆盖范围分析异步处理接口", notes = "覆盖范围分析异步处理接口")
	@ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
	@PostMapping("/area/task")
	public Result<UUID> saveCalculateData(@RequestBody CalcAreaStForm calcAreaStForm) {
		return Result.success(coverageCalculateService.saveCalculateData(calcAreaStForm));
	}

	/**
	 * 通过UUID查询缓存数据
	 *
	 * @param uuid
	 * @return
	 */
	@ApiOperation(value = "通过UUID查询缓存数据", notes = "通过UUID查询缓存数据")
	@ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
	@PostMapping("/area/getData")
	public Result<AreaCalcOutVo> getByUUID(@RequestParam UUID uuid) {
		return Result.success(coverageCalculateService.getByUUID(uuid));
	}

	/**
	 * 高程同源新算法 覆盖范围分析异步处理接口
	 *
	 * @param areaLineCalcForm
	 * @return
	 */
	@ApiOperation(value = "高程同源新算法 覆盖范围分析异步处理接口", notes = "高程同源新算法 覆盖范围分析异步处理接口")
	@ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
	@PostMapping("/area/Line/task")
	public Result<UUID> saveCalculateLineData(@RequestBody AreaLineCalcForm areaLineCalcForm) {
		return Result.success(coverageCalculateService.saveCalculateLineData(areaLineCalcForm));
	}

	/**
	 * 通过UUID查询高程同源计算结果缓存数据
	 *
	 * @param uuid
	 * @return
	 */
	@ApiOperation(value = "通过UUID查询高程同源计算结果缓存数据", notes = "通过UUID查询高程同源计算结果缓存数据")
	@ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
	@PostMapping("/area/getCalculateData")
	public Result<AreaCalcLineOutVo> getDataByUUID(@RequestParam UUID uuid) {
		return Result.success(coverageCalculateService.getDataByUUID(uuid));
	}

	/**
	 * 最大通信范围计算
	 *
	 * @param requestMsgRadiusInput
	 * @return
	 */
	@ApiOperation(value = "最大通信范围计算", notes = "最大通信范围计算")
	@ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
	@PostMapping("/communication/calculateRadius")
	public Result<RadiusOutputVO> calculateRadius(@RequestBody RequestMsgRadiusInput requestMsgRadiusInput) {
		return Result.success(coverageCalculateService.radiusCalc(requestMsgRadiusInput));
	}

	@ApiOperation(value = "通信覆盖计算", notes = "通信覆盖计算")
	@ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
	@PostMapping("/communication/communAreaCalc")
	public Result<List<CommunAreaOutputVo>> CommunAreaCalc(@RequestBody RequestMsgRadiusInput requestMsgRadiusInput) {
		return Result.success(coverageCalculateService.communAreaCalc(requestMsgRadiusInput));
	}

	/**
	 * 卫星通视计算[覆盖]
	 *
	 * @param visibilityCalcTypeInput
	 * @return
	 */
	@ApiOperation(value = "卫星通视计算[覆盖]", notes = "卫星通视计算[覆盖]")
	@ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
	@PostMapping("/satellites/calculateThrough")
	public Result<ThroughCalVo> calculateThrough(@RequestBody requestMsgVisibilityCalcTypeInput visibilityCalcTypeInput) {
		return Result.success(coverageCalculateService.calculateThrough(visibilityCalcTypeInput));
	}

	/**
	 * 通视包络计算
	 *
	 * @param visibilityCalcByAngleInput
	 * @return
	 */
	@ApiOperation(value = "通视包络计算", notes = "通视包络计算")
	@ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
	@PostMapping("/satellites/calculateThroughByAngle")
	public Result<ThroughCalVo> calculateThroughByAngle(@RequestBody requestMsgVisibilityCalcByAngleInput visibilityCalcByAngleInput) {
		return Result.success(coverageCalculateService.calculateThroughByAngle(visibilityCalcByAngleInput));
	}

	/**
	 * 传播模型详细匹配(考虑频率，距离等参数)
	 *
	 * @param requestMsgALL
	 * @return
	 */
	@ApiOperation(value = "传播模型详细匹配(考虑频率，距离等参数)", notes = "传播模型详细匹配(考虑频率，距离等参数)")
	@ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
	@PostMapping("/propMatch/calculateAll")
	public Result<MatchOutputVO> calculateAll(@RequestBody RequestMsgALL requestMsgALL) {
		return Result.success(coverageCalculateService.calculateAll(requestMsgALL));
	}

	/**
	 * 传播模型匹配(只考虑平台类型)
	 *
	 * @param requestMsg
	 * @return
	 */
	@ApiOperation(value = "传播模型匹配(只考虑平台类型)", notes = "传播模型匹配(只考虑平台类型)")
	@ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
	@PostMapping("/propMatch/calculate")
	public Result<MatchOutputVO> calculate(@RequestBody RequestMsg requestMsg) {
		return Result.success(coverageCalculateService.calculate(requestMsg));
	}

	/**
	 * 包络融合计算
	 *
	 * @param visibilityCalcByAngleInputs
	 * @return
	 */
	@ApiOperation(value = "包络融合计算", notes = "包络融合计算")
	@ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
	@PostMapping("/calculateThroughMerge")
	public Result<ThroughCalVo> calculateThroughMerge(@RequestBody requestMsgVisibilityCalcByAngleInput visibilityCalcByAngleInputs) {
		return Result.success(coverageCalculateService.calculateThroughMerge(visibilityCalcByAngleInputs));
	}

	/**
	 * 侦察计算
	 *
	 * @param requestMsgScoutInput
	 * @return
	 */
	@ApiOperation(value = "侦察计算", notes = "侦察计算")
	@ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
	@PostMapping("/calculateScout")
	public Result<ScoutOutputVO> calculateScout(@RequestBody RequestMsgScoutInput requestMsgScoutInput) {
		return Result.success(coverageCalculateService.calculateScout(requestMsgScoutInput));
	}

	/**
	 * 下发天线下载地址
	 *
	 * @param requestMsgAntDown
	 * @return
	 */
	@ApiOperation(value = "下发天线下载地址", notes = "下发天线下载地址")
	@ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
	@PostMapping("/sendAntUrl")
	public Result sendAntUrl(@RequestBody RequestMsgAntDown requestMsgAntDown) {
		coverageCalculateService.sendAntUrl(requestMsgAntDown);
		return Result.success();
	}

}
