package com.vire.code.instruction.controller;

import com.vire.code.entity.vo.Result;

import com.vire.code.instruction.entity.form.module.InstructionModuleAddForm;
import com.vire.code.instruction.entity.form.module.InstructionModuleEditForm;
import com.vire.code.instruction.entity.form.module.InstructionModuleSearchForm;
import com.vire.code.instruction.entity.form.video.InstructionVideoAddForm;
import com.vire.code.instruction.entity.form.video.InstructionVideoEditForm;
import com.vire.code.instruction.entity.form.video.InstructionVideoSearchForm;
import com.vire.code.instruction.entity.model.InstructionModule;
import com.vire.code.instruction.entity.vo.video.InstructionVideoVO;
import com.vire.code.instruction.service.IInstructionVideoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;


/**
 * <p>
 * 使用说明视频表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 14:44:22
 */
@RestController
@Api(tags = "使用说明视频表服务", value = "使用说明视频表服务")
@RequestMapping("/instruction-video")
public class InstructionVideoController {

    @Resource
    private IInstructionVideoService instructionVideoService;

    @GetMapping
    @ApiOperation(value = "查询使用说明视频列表")
    public Result<List<InstructionVideoVO>> list(InstructionVideoSearchForm instructionVideoSearchForm) {
        return Result.success(instructionVideoService.list(instructionVideoSearchForm));
    }

    @PostMapping
    @ApiOperation(value = "新增使用说明视频")
    public Result<?> create(@Valid InstructionVideoAddForm instructionVideoAddForm) {
        instructionVideoService.create(instructionVideoAddForm);
        return Result.success();
    }

    @PutMapping
    @ApiOperation(value = "修改使用说明视频")
    public Result<?> update(@Valid InstructionVideoEditForm instructionVideoEditForm) {
        instructionVideoService.update(instructionVideoEditForm);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除使用说明视频")
    public Result<?> delete(@RequestParam(value = "id") Long id) {
        instructionVideoService.delete(id);
        return Result.success();
    }
}
