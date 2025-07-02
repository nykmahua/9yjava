package com.vire.code.scenario.module.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.form.RadarForm;
import com.vire.code.scenario.module.entity.form.RadarSearchForm;
import com.vire.code.scenario.module.entity.form.RadarUpdateForm;
import com.vire.code.scenario.module.entity.vo.RadarSearchVO;
import com.vire.code.scenario.module.service.IRadarService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/10 11:23
 */
@Api(tags = "雷达数据相关接口")
@RestController
@RequestMapping("/radar")
public class RadarController {

    @Autowired
    private IRadarService radarService;

    /**
     * 天线方向图
     * @return
     */
    @ApiOperation(value = "天线方向图")
    @PostMapping("/antennaVis")
    public Result<Double[][]> antennaVis(@RequestBody @Validated RadarForm radarForm) {
        Double[][] res = radarService.antenna(radarForm);
        return Result.success(res);
    }

    /**
     * 雷达目标特性
     */
    @ApiOperation(value = "雷达目标特性RCS", notes = "雷达目标特性RCS")
    @ResponseBody
    @PostMapping("/radar-rcs")
    public Result<Double[][]> radarRcs(@RequestBody @Validated RadarForm radarForm) {
        return Result.success(radarService.radarRcs(radarForm));
    }

    @ApiOperation(value = "雷达探测性能", notes = "雷达探测性能）")
    @ApiResponses(@ApiResponse(code = 200, message = "处理成功", response = Result.class))
    @ResponseBody
    @PostMapping("/radar-search")
    public Result<List<RadarSearchVO>> radarSearch(@RequestBody @Validated RadarSearchForm radarForm) {
        return Result.success(radarService.radarSearch(radarForm));
    }

    @ApiOperation(value = "查询雷达目标特性模型文件内容")
    @PostMapping(value = "/getSignature")
    public Result<String> getSignature(@RequestBody @Validated RadarForm radarForm) {
        return Result.success(radarService.getSignature(radarForm));
    }

    @ApiOperation(value = "修改雷达目标特性模型文件内容")
    @PostMapping(value = "/updateSignature")
    public Result<?> updateSignature(@RequestBody @Validated RadarUpdateForm radarForm) {
        radarService.updateSignature(radarForm);
        return Result.success(true);
    }
}
