package com.vire.code.instruction.controller;


import com.vire.code.entity.vo.Result;
import com.vire.code.instruction.entity.form.banner.InstructionBannerAddForm;
import com.vire.code.instruction.entity.form.banner.InstructionBannerEditForm;
import com.vire.code.instruction.entity.form.banner.InstructionBannerSearchForm;
import com.vire.code.instruction.entity.form.module.InstructionModuleAddForm;
import com.vire.code.instruction.entity.form.module.InstructionModuleEditForm;
import com.vire.code.instruction.entity.form.module.InstructionModuleSearchForm;
import com.vire.code.instruction.entity.model.InstructionModule;
import com.vire.code.instruction.entity.vo.banner.InstructionBannerVO;
import com.vire.code.instruction.service.IInstructionBannerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 使用说明轮播图服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 14:44:21
 */
@RestController
@Api(tags = "使用说明轮播图服务", value = "使用说明轮播图服务")
@RequestMapping("/instruction-banner")
public class InstructionBannerController {

    @Resource
    private IInstructionBannerService instructionBannerService;

    @GetMapping
    @ApiOperation(value = "查询使用说明轮播图列表")
    public Result<List<InstructionBannerVO>> list(InstructionBannerSearchForm instructionBannerSearchForm) {
        return Result.success(instructionBannerService.list(instructionBannerSearchForm));
    }

    @PostMapping
    @ApiOperation(value = "新增使用说明轮播图")
    public Result<?> create(@Valid InstructionBannerAddForm instructionBannerAddForm) {
        instructionBannerService.create(instructionBannerAddForm);
        return Result.success();
    }

    @PutMapping
    @ApiOperation(value = "修改使用说明轮播图")
    public Result<?> update(@Valid InstructionBannerEditForm instructionBannerEditForm) {
        instructionBannerService.update(instructionBannerEditForm);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除使用说明轮播图")
    public Result<?> delete(@RequestParam(value = "id") Long id) {
        instructionBannerService.delete(id);
        return Result.success();
    }

}
