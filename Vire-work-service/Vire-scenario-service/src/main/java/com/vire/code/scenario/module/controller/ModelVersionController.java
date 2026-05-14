package com.vire.code.scenario.module.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.form.model.version.ModelVersionReleaseRequest;
import com.vire.code.scenario.module.entity.form.model.version.ModelVersionSearchRequest;
import com.vire.code.scenario.module.entity.form.model.version.ModelVersionSwitchRequest;
import com.vire.code.scenario.module.entity.vo.ModelVersionVO;
import com.vire.code.scenario.module.service.IModelVersionService;
import com.vire.code.scenario.module.service.ModelLibraryFacade;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import javax.validation.Valid;

/**
 * <p>
 * 模型库版本表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-05-13 15:39:09
 */
@RestController
@Api(tags = "模型库版本表服务", value = "模型库版本表服务")
@RequestMapping("/model-version")
@Validated
public class ModelVersionController {

    @Resource
    private IModelVersionService modelVersionService;

    @Resource
    private ModelLibraryFacade modelLibraryFacade;

    @GetMapping
    @ApiOperation(value = "获取模型库版本表列表")
    public Result<List<ModelVersionVO>> list(ModelVersionSearchRequest searchRequest) {
        List<ModelVersionVO> modelVersionList = modelVersionService.list(searchRequest);
        return Result.success(modelVersionList);
    }

    @PostMapping("/release-version")
    @ApiOperation(value = "发布版本")
    public Result<?> release(@Valid @RequestBody ModelVersionReleaseRequest request) throws Exception {
        modelLibraryFacade.release(request);
        return Result.success();
    }

    @PostMapping("/switch-version")
    @ApiOperation(value = "切换版本")
    public Result<?> switchVersion(@Valid @RequestBody ModelVersionSwitchRequest request) throws Exception {
        modelLibraryFacade.switchVersion(request);
        return Result.success();
    }

    @GetMapping("/get-version-name")
    @ApiOperation(value = "获取模型库版本名称")
    public Result<String> getVersionName(ModelVersionSearchRequest searchRequest) {
        return Result.success(modelLibraryFacade.getVersionName(searchRequest));
    }

    @GetMapping("/get-current-version-name")
    @ApiOperation(value = "获取当前模型库使用版本名称")
    public Result<String> getCurrentVersionName(ModelVersionSearchRequest searchRequest) {
        return Result.success(modelLibraryFacade.getCurrentVersionName(searchRequest));
    }
}
