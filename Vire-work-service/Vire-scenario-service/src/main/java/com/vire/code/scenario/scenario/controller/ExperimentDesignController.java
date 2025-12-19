package com.vire.code.scenario.scenario.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.model.ExperimentDesign;
import com.vire.code.scenario.scenario.entity.model.ExperimentDesignBatchScenario;
import com.vire.code.scenario.scenario.entity.vo.ExperimentDesignBatchVoToLc;
import com.vire.code.scenario.scenario.entity.vo.ExperimentDesignVo;
import com.vire.code.scenario.scenario.entity.vo.ExperimentDesignVoToLc;
import com.vire.code.scenario.scenario.mapper.ExperimentDesignBatchScenarioMapper;
import com.vire.code.scenario.scenario.service.IExperimentDesignService;
import com.vire.code.scenario.scenario.service.provider.ExperimentDesignProvider;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/5 18:01
 */
@Api(value = "实验设计", tags = "实验设计")
@RequestMapping("/experimentDesign")
@RestController
public class ExperimentDesignController {

    @Autowired
    private IExperimentDesignService experimentDesignService;
    @Autowired
    private ExperimentDesignProvider designProvider;
    @Autowired
    private ExperimentDesignBatchScenarioMapper experimentDesignBatchScenarioMapper;

    @ApiOperation(value = "添加实验方案")
    @PostMapping("/addDesign")
    public Result<String> addDesign(@RequestBody @Validated AddExperimentDesignPara para) {
        experimentDesignService.addDesign(para);
        return Result.success("添加成功");
    }

    @ApiOperation(value = "编辑实验方案")
    @PostMapping("/editDesign")
    public Result<String> editDesign(@RequestBody @Validated EditExperimentDesignPara para) {
        experimentDesignService.editDesign(para);
        return Result.success("编辑成功");
    }

    @ApiOperation(value = "复制实验方案")
    @PostMapping("/copyDesign")
    public Result<String> copyDesign(@RequestBody @Validated CopyExperimentDesignPara para) {
        experimentDesignService.copyDesign(para);
        return Result.success("复制成功");
    }

    @ApiOperation(value = "查询实验方案列表")
    @GetMapping("/list")
    public Result<List<ExperimentDesignVo>> list(@RequestParam Long scenarioId,
                                                 @RequestParam String startupFile,
                                                 @RequestParam(required = false) String searchKey) {
        List<ExperimentDesignVo> list = experimentDesignService.list(scenarioId, startupFile, searchKey);
        return Result.success(list);
    }

    @ApiOperation(value = "方案详情")
    @GetMapping("/getById")
    public Result<ExperimentDesignVo> getById(@RequestParam Long designId, @RequestParam(required = false) Long scenarioId) {
        ExperimentDesign design = designProvider.getById(designId);
        ExperimentDesignVo experimentDesignVo = BeanUtil.copyProperties(design, ExperimentDesignVo.class);
        if (StringUtils.isEmpty(experimentDesignVo.getStartupFile())) {
            ExperimentDesignBatchScenario batchScenario = experimentDesignBatchScenarioMapper.selectOne(new LambdaQueryWrapper<ExperimentDesignBatchScenario>()
                    .eq(ExperimentDesignBatchScenario::getDesignId, designId).eq(ExperimentDesignBatchScenario::getScenarioId, scenarioId));
            experimentDesignVo.setStartupFile(batchScenario.getStartupFile());
        }
        return Result.success(experimentDesignVo);
    }

    @ApiOperation(value = "删除实验方案")
    @GetMapping("/delDesignById")
    public Result<String> delDesignById(@RequestParam Long designId) {
        experimentDesignService.delDesignById(designId);
        return Result.success("删除成功");
    }

    @ApiOperation(value = "获取指定ID的试验方案信息")
    @GetMapping("/getByIds")
    public Result<Map<Long, ExperimentDesignVo>> infoMap(@RequestParam String designIds) {
        List<Long> ids = Arrays.stream(designIds.split(",")).map(Long::parseLong).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(ids)) {
            return Result.success(Collections.emptyMap());
        }
        List<ExperimentDesign> designs = designProvider.listByIds(ids);
        return Result.success(designs.stream()
                .map(a -> BeanUtil.copyProperties(a, ExperimentDesignVo.class))
                .collect(Collectors.toMap(ExperimentDesignVo::getId, a -> a)));
    }

    //---LC---
    @ApiOperation(value = "添加实验方案-单想定")
    @PostMapping("/addDesignToLc")
    public Result<String> addDesignToLc(@RequestBody @Validated AddExperimentDesignParaToLc para) {
        experimentDesignService.addDesignToLc(para);
        return Result.success("添加成功");
    }

    @ApiOperation(value = "编辑实验方案-单想定")
    @PostMapping("/editDesignToLc")
    public Result<String> editDesignToLc(@RequestBody @Validated EditExperimentDesignParaToLc para) {
        experimentDesignService.editDesignToLc(para);
        return Result.success("编辑成功");
    }

    @ApiOperation(value = "复制实验方案-单想定")
    @PostMapping("/copyDesignToLc")
    public Result<String> copyDesignToLc(@RequestBody @Validated CopyExperimentDesignParaToLc para) {
        experimentDesignService.copyDesignToLc(para);
        return Result.success("复制成功");
    }

    @ApiOperation(value = "查询实验方案列表-单想定")
    @GetMapping("/listToLc")
    public Result<List<ExperimentDesignVoToLc>> listToLc(
            @RequestParam(required = false) Long scenarioId,
            @RequestParam(required = false) String searchKey) {
        List<ExperimentDesignVoToLc> list = experimentDesignService.listToLc(scenarioId, searchKey);
        return Result.success(list);
    }

    @ApiOperation(value = "添加实验方案-多想定")
    @PostMapping("/addDesignBatchToLc")
    public Result<String> addDesignBatchToLc(@RequestBody @Validated EditExperimentDesignBatchParaToLc para) {
        experimentDesignService.addDesignBatchToLc(para);
        return Result.success("添加成功");
    }

    @ApiOperation(value = "编辑实验方案-多想定")
    @PostMapping("/editDesignBatchToLc")
    public Result<String> editDesignBatchToLc(@RequestBody @Validated EditExperimentDesignBatchParaToLc para) {

        experimentDesignService.editDesignBatchToLc(para);
        return Result.success("编辑成功");
    }


    @ApiOperation(value = "查询实验方案列表-多想定")
    @GetMapping("/listBatchToLc")
    public Result<List<ExperimentDesignBatchVoToLc>> listBatchToLc(
            @RequestParam(required = false) Long scenarioId,
            @RequestParam(required = false) String searchKey) {
        List<ExperimentDesignBatchVoToLc> list = experimentDesignService.listBatchToLc(scenarioId, searchKey);
        return Result.success(list);
    }


}
