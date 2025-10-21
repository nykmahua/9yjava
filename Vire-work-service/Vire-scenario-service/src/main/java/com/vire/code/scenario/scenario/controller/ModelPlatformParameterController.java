package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.EditModelPlatformParameter;
import com.vire.code.scenario.scenario.entity.form.EquivalentPlatformCreateRequest;
import com.vire.code.scenario.scenario.entity.form.ModelPlatformParameterForm;
import com.vire.code.scenario.scenario.service.IModelPlatformParameterService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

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
public class ModelPlatformParameterController {

    @Resource
    private IModelPlatformParameterService modelPlatformParameterService;

    @ApiOperation(value = "获取平台模型参数列表", notes = "获取平台模型参数列表")
    @GetMapping("/get-model-platform")
    public Result<?> getModelPlatformParameter(ModelPlatformParameterForm request) {
        return Result.success(modelPlatformParameterService.getModelPlatformParameter(request));
    }

    @ApiOperation(value = "编辑平台模型参数", notes = "编辑平台模型参数")
    @PutMapping("/edit-model-platform")
    public Result<?> editModelPlatformParameter(@RequestBody EquivalentPlatformCreateRequest request) {
        modelPlatformParameterService.editModelPlatformParameter(request);
        return Result.success();
    }

    @ApiOperation(value = "删除平台模型参数", notes = "删除平台模型参数")
    @DeleteMapping("/delete-model-platform")
    public Result<?> deleteModelPlatformParameter(@RequestBody EquivalentPlatformCreateRequest request) {
        modelPlatformParameterService.deleteModelPlatformParameter(request);
        return Result.success();
    }
}
