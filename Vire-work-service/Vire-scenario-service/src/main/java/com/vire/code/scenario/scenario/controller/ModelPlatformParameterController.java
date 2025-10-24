package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.form.NetworkProtocolModelGetResponse;
import com.vire.code.scenario.scenario.entity.form.AddModelPlatformParameter;
import com.vire.code.scenario.scenario.entity.form.EditModelPlatformParameter;
import com.vire.code.scenario.scenario.entity.form.EquivalentPlatformCreateRequest;
import com.vire.code.scenario.scenario.entity.form.ModelPlatformParameterForm;
import com.vire.code.scenario.scenario.entity.vo.ModelPlatformParameterVO;
import com.vire.code.scenario.scenario.service.IModelPlatformParameterService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 平台模型参数表 前端控制器
 * </p>
 *
 * @author xk@vire.cn
 * @date 2025-10-21 09:51:49
 */
@RestController
@Api(tags = "平台模型参数表管理接口", value = "平台模型参数表管理接口")
@RequestMapping("/model-platform-parameter")
@Validated
public class ModelPlatformParameterController {

    @Resource
    private IModelPlatformParameterService modelPlatformParameterService;

    @ApiOperation(value = "获取平台模型参数列表", notes = "获取平台模型参数列表")
    @GetMapping
    public Result<List<ModelPlatformParameterVO>> getModelPlatformParameter(ModelPlatformParameterForm request) {
        return Result.success(modelPlatformParameterService.getModelPlatformParameterList(request));
    }

    @ApiOperation(value = "新增平台模型参数", notes = "新增平台模型参数")
    @PostMapping
    public Result<Void> saveModelPlatformParameter(@Valid @RequestBody AddModelPlatformParameter request) {
        modelPlatformParameterService.saveModelPlatformParameter(request);
        return Result.success();
    }

    @ApiOperation(value = "编辑平台模型参数", notes = "编辑平台模型参数")
    @PutMapping
    public Result<Void> editModelPlatformParameter(@Valid @RequestBody EditModelPlatformParameter request) {
        modelPlatformParameterService.editModelPlatformParameter(request);
        return Result.success();
    }

    @ApiOperation("获取等效模型数据")
    @GetMapping("/{id}")
    public Result<ModelPlatformParameterVO> getNetworkProtocolModel(@PathVariable Long id
    ) {
        ModelPlatformParameterVO resp = modelPlatformParameterService.getModelPlatformParameter(id);
        return Result.success(resp);
    }

    @ApiOperation(value = "删除平台模型参数", notes = "删除平台模型参数")
    @DeleteMapping("/{id}")
    public Result<Void> deleteModelPlatformParameter(@PathVariable Long id) {
        modelPlatformParameterService.deleteModelPlatformParameter(id);
        return Result.success();
    }
}
