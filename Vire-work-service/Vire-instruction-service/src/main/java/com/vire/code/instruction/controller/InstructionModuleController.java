package com.vire.code.instruction.controller;


import com.vire.code.entity.vo.Result;
import com.vire.code.instruction.entity.form.module.InstructionModuleAddForm;
import com.vire.code.instruction.entity.form.module.InstructionModuleEditForm;
import com.vire.code.instruction.entity.form.module.InstructionModuleSearchForm;
import com.vire.code.instruction.entity.model.InstructionModule;
import com.vire.code.instruction.entity.vo.module.InstructionModuleVO;
import com.vire.code.instruction.service.IInstructionModuleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;


/**
 * <p>
 * 使用说明模块表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 14:44:22
 */
@RestController
@Api(tags = "使用说明模块表服务", value = "使用说明模块表服务")
@RequestMapping("/instruction-module")
public class InstructionModuleController {

    @Resource
    private IInstructionModuleService instructionModuleService;

    @GetMapping
    @ApiOperation(value = "查询使用说明模块列表")
    public Result<List<InstructionModuleVO>> list(InstructionModuleSearchForm instructionModuleSearchForm) {
        return Result.success(instructionModuleService.list(instructionModuleSearchForm));
    }

    @PostMapping
    @ApiOperation(value = "新增使用说明模块")
    public Result<?> create(@Valid @RequestBody InstructionModuleAddForm instructionModuleAddForm) {
        instructionModuleService.create(instructionModuleAddForm);
        return Result.success();
    }

    @PutMapping
    @ApiOperation(value = "修改使用说明模块")
    public Result<?> update(@Valid @RequestBody InstructionModuleEditForm instructionModuleEditForm) {
        instructionModuleService.update(instructionModuleEditForm);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除使用说明模块")
    public Result<?> delete(@RequestParam(value = "id") Long id) {
        instructionModuleService.delete(id);
        return Result.success();
    }
}
