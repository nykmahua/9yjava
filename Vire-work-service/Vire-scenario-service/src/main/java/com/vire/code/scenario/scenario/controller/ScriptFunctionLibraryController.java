package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.model.ScriptFunctionLibrary;
import com.vire.code.scenario.scenario.entity.form.ScriptFunctionLibrarySearchRequest;
import com.vire.code.scenario.scenario.entity.form.ScriptFunctionLibrarySaveRequest;
import com.vire.code.scenario.scenario.entity.form.ScriptFunctionLibraryEditRequest;
import com.vire.code.scenario.scenario.entity.form.ScriptFunctionLibraryDeleteRequest;
import com.vire.code.scenario.scenario.entity.vo.ScriptFunctionLibraryVO;
import com.vire.code.scenario.scenario.entity.vo.ScriptFunctionLibraryInfoVO;
import com.vire.code.scenario.scenario.service.IScriptFunctionLibraryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;
import javax.validation.Valid;

/**
 * <p>
 * 脚本函数库服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-05-08 09:14:32
 */
@RestController
@Api(tags = "脚本函数库服务", value = "脚本函数库服务")
@RequestMapping("/script-function-library")
@Validated
public class ScriptFunctionLibraryController {

    @Resource
    private IScriptFunctionLibraryService scriptFunctionLibraryService;

    @GetMapping
    @ApiOperation(value = "获取脚本函数库列表")
    public Result<List<ScriptFunctionLibraryVO>> list(ScriptFunctionLibrarySearchRequest searchRequest) {
        List<ScriptFunctionLibraryVO> scriptFunctionLibraryList = scriptFunctionLibraryService.list(searchRequest);
        return Result.success(scriptFunctionLibraryList);
    }

    @PostMapping
    @ApiOperation(value = "创建脚本函数库")
    public Result<Long> create(@Valid ScriptFunctionLibrarySaveRequest saveRequest) {
        return Result.success( scriptFunctionLibraryService.create(saveRequest));
    }

    @PutMapping
    @ApiOperation(value = "修改脚本函数库")
    public Result<?> update(@Valid @RequestBody ScriptFunctionLibraryEditRequest editRequest) {
        scriptFunctionLibraryService.update(editRequest);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除脚本函数库")
    public Result<?> delete(@RequestParam(value = "id") Long id) {
        scriptFunctionLibraryService.delete(id);
        return Result.success();
    }
}
