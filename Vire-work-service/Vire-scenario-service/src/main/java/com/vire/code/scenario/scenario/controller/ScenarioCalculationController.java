package com.vire.code.scenario.scenario.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.service.IRadarJammerAnalyzeService;
import com.vire.code.scenario.scenario.service.IScenarioCalculationService;
import com.vire.code.scenario.scenario.utils.Point3D;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author
 * @description:
 * @date 2022/7/21 16:08
 */
@RestController
@RequestMapping("/calculation")
@Api(tags = "想定地图计算接口服务", value = "想定地图计算接口服务")
public class ScenarioCalculationController {

    @Autowired
    private IScenarioCalculationService scenarioCalculationService;

    @Autowired
    private IRadarJammerAnalyzeService radarJammerAnalyzeService;

    @ApiOperation(value = "根据中心点和半径以及角度生成圆的坐标", notes = "根据中心点和半径以及角度生成圆的坐标")
    @ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
    @PostMapping("/round/point")
    public Result<List<Point3D>> getRoundPoint(@RequestBody CircleCalculationForm calculationForm) {
        return Result.success(scenarioCalculationService.getRoundPoint(calculationForm));
    }

    @ApiOperation(value = "根据一点的坐标得到折线点的集合", notes = "根据一点的坐标得到折线点的集合")
    @ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
    @PostMapping("/broken/line")
    public Result<List<Point3D>> getBrokenLine(@RequestBody LineCalculationForm calculationForm) {
        return Result.success(scenarioCalculationService.getBrokenLine(calculationForm));
    }

    @ApiOperation(value = "根据一点的坐标得到回字形点的集合", notes = "根据一点的坐标得到回字形点的集合")
    @ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
    @PostMapping("/return")
    public Result<List<Point3D>> getReturn(@RequestBody ReturnCalculationForm calculationForm) {
        return Result.success(scenarioCalculationService.getReturn(calculationForm));
    }

    @ApiOperation(value = "根据一点的坐标得到椭圆形点的集合", notes = "根据一点的坐标得到椭圆形点的集合")
    @ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
    @PostMapping("/ellipse")
    public Result<List<Point3D>> getEllipse(@RequestBody EllipseCalculationForm calculationForm) {
        return Result.success(scenarioCalculationService.getEllipse(calculationForm));
    }

    @ApiOperation(value = "根据一点的坐标得到跑道形点的集合", notes = "根据一点的坐标得到跑道形点的集合")
    @ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
    @PostMapping("/track")
    public Result<List<Point3D>> getTrack(@RequestBody TrackCalculationForm calculationForm) {
        return Result.success(scenarioCalculationService.getTrack(calculationForm));
    }

    @ApiOperation(value = "根据一点的坐标得到八字形点的集合", notes = "根据一点的坐标得到八字形点的集合")
    @ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
    @PostMapping("/eight")
    public Result<List<Point3D>> getEight(@RequestBody EightCalculationForm calculationForm) {
        return Result.success(scenarioCalculationService.getEight(calculationForm));
    }

    @ApiOperation(value = "根据一点的坐标得到八字形点的集合", notes = "根据一点的坐标得到八字形点的集合")
    @ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
    @PostMapping("/eightForLc")
    public Result<List<Point3D>> getEightForLc(@RequestBody EightCalculationFormForLc calculationForm) {
        return Result.success(scenarioCalculationService.getEightForLc(calculationForm));
    }

    @ApiOperation(value = "根据经纬度，方位角，距离计算出平移的经纬度集合", notes = "根据经纬度，方位角，距离计算出平移的经纬度集合")
    @ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
    @PostMapping("/translationLc")
    public Result<List<List<Point3D>>> getTranslationLc(@RequestBody TranslationFormForLc calculationForm) {
        return Result.success(scenarioCalculationService.getTranslationLc(calculationForm));
    }

    @ApiOperation(value = "根据一点的坐标得到矩形点的集合", notes = "根据一点的坐标得到矩形点的集合")
    @ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
    @PostMapping("/rectangleLc")
    public Result<List<Point3D>> getRectangleLc(@RequestBody RectangleFormForLc rectangleFormForLc) {
        return Result.success(scenarioCalculationService.getRectangleLc(rectangleFormForLc));
    }

    @ApiOperation(value = "生成曲线路径", notes = "根据起点、方向、点间距和振幅生成曲线路径")
    @PostMapping("/generateWave")
    public Result<List<Point3D>> getGenerateWave(@RequestBody GenerateWaveForm form) {
        return Result.success(scenarioCalculationService.getGenerateWave(form));
    }

    @ApiOperation(value = "生成梳形路径", notes = "根据起点、方向、点间距和振幅生成梳形路径")
    @PostMapping("/generateSawtooth")
    public Result<List<Point3D>> getGenerateSawtooth(@RequestBody GenerateWaveForm form) {
        return Result.success(scenarioCalculationService.getGenerateSawtooth(form));
    }

    @ApiOperation(value = "生成折线路径", notes = "根据起点、两段距离和转向角生成折线路径")
    @PostMapping("/polyline")
    public Result<List<Point3D>> getPolyline(@RequestBody PolylineForm polylineForm) {
        return Result.success(scenarioCalculationService.getPolyline(polylineForm));
    }

    @ApiOperation(value = "获取雷达/干扰机平台")
    @GetMapping(value = "/getRadarOrJamCoverList")
    public Result<JsonNode> getRadarOrJamCoverList(@RequestParam String scenarioEditId) {
        return Result.success(radarJammerAnalyzeService.getRadarOrJamCoverList(scenarioEditId));
    }

    @ApiOperation(value = "计算威力", notes = "计算威力")
    @PostMapping("/calc-strength")
    public Result<RadarJammerStrengthCalResponse> calStrength(@Validated @RequestBody RadarJammerStrengthCalRequest request) {
        RadarJammerStrengthCalResponse response = radarJammerAnalyzeService.calStrength(request);
        return Result.success(response);
    }

}
