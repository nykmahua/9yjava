package com.vire.code.scenario.module.controller;

import com.vire.code.base.entity.vo.ResultPage;
import com.vire.code.scenario.module.entity.form.ModelMetaInfoAddForm;
import com.vire.code.scenario.module.entity.form.ModelMetaInfoQueryForm;
import com.vire.code.scenario.module.entity.form.ModelMetaInfoSearchForm;
import com.vire.code.scenario.module.entity.vo.ModelMetaInfoVo;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.service.IModelMetaInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * @author limeijin@vire.cn
 * @since 2024/8/28 18:36
 */
@RestController
@RequestMapping("/modelMeta")
@Api(value = "模型元数据控制器", tags = "模型元数据控制器")
public class ModelMetaInfoController {

    @Autowired
    private IModelMetaInfoService modelMetaInfoService;

    /**
     * 新增模型元数据
     */
    @ApiOperation(value = "新增模型元数据")
    @PostMapping("/save")
    public Result<?> save(@RequestBody @Validated ModelMetaInfoAddForm addForm) {
        modelMetaInfoService.save(addForm);
        return Result.success("保存成功");
    }

    /**
     * 查询模型元数据列表
     */
    @ApiOperation(value = "查询模型元数据列表")
    @PostMapping("/search")
    public Result<ResultPage<ModelMetaInfoVo>> search(@Valid @RequestBody ModelMetaInfoSearchForm searchForm) {
        ResultPage<ModelMetaInfoVo> search = modelMetaInfoService.search(searchForm);
        return Result.success(search);
    }

    @ApiOperation(value = "获取模型元数据")
    @PostMapping("/list")
    public Result<Map<String, ModelMetaInfoVo>> listByModuleNameList(@Valid @RequestBody List<ModelMetaInfoQueryForm> searchForms) {
        Map<String, ModelMetaInfoVo> result = modelMetaInfoService.listByModuleNameList(searchForms);
        return Result.success(result);
    }

    @ApiOperation(value = "获取所有模型元数据")
    @PostMapping("/listAll")
    public Result<List<ModelMetaInfoVo>> listAll() {
        List<ModelMetaInfoVo> result = modelMetaInfoService.listAll();
        return Result.success(result);
    }

    /**
     * 删除模型库
     */
    @ApiOperation(value = "删除模型元数据")
    @PostMapping("/del")
    public Result<String> del(@RequestParam("module") String module) {
        modelMetaInfoService.remove(module);
        return Result.success("删除成功");
    }


}
