package com.vire.code.evaluate.controller;

import com.vire.code.evaluate.entity.dto.GenerateWeightAdcDto;
import com.vire.code.evaluate.entity.dto.GenerateWeightAhpDto;
import com.vire.code.evaluate.entity.vo.WeightItemVo;
import com.vire.code.evaluate.entity.form.WeightAllocationSaveForm;
import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.service.IWeightAllocationService;
import com.vire.code.user_auth_starter.annotation.NoLogin;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 权重配置信息 前端控制器
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:47
 */
@RestController
@Api(tags = "权重配置信息管理接口", value = "权重配置信息管理接口")
@RequestMapping("/weight-allocation")
public class WeightAllocationController {

    @Autowired
    private IWeightAllocationService weightAllocationService;

    @ApiOperation("给指定一、二级节点设置权重信息")
    @PostMapping("/setWeightByNodeId")
    public Result<String> setWeightByNodeId(@RequestBody @Valid WeightAllocationSaveForm weight) {
        weightAllocationService.setWeightByNodeId(weight);
        return Result.success("ok");
    }

    @ApiOperation("从excel文件中设置节点权重")
    @PostMapping("/setWeightByExcel")
    public Result<String> setWeightByExcel(@RequestParam Integer nodeId,
                                      @RequestParam MultipartFile file) throws Exception {
        weightAllocationService.setWeightByExcel(nodeId, file);
        return Result.success("ok");
    }

    @ApiOperation("导出某节点的权重")
    @GetMapping("/exportWeightExcel")
    @NoLogin
    public void exportWeightExcel(@RequestParam Integer nodeId,
                                       HttpServletResponse response) throws Exception {
        weightAllocationService.exportWeightExcel(nodeId, response);
    }

    @ApiOperation("根据AHP算法生成权重")
    @PostMapping("/generateWeight/AHP")
    public Result<List<WeightItemVo>> generateWeightAhp(@RequestBody @Valid GenerateWeightAhpDto para) {
        List<WeightItemVo> weights = weightAllocationService.generateWeightAhp(para);
        return Result.success(weights);
    }

    @ApiOperation("根据ADC算法生成权重")
    @PostMapping("/generateWeight/ADC")
    public Result<List<WeightItemVo>> generateWeightAdc(@RequestBody @Valid GenerateWeightAdcDto para) {
        List<WeightItemVo> weights = weightAllocationService.generateWeightAdc(para);
        return Result.success(weights);
    }

}
