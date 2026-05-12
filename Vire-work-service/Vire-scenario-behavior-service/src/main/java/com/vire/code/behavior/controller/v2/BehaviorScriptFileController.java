package com.vire.code.behavior.controller.v2;

import com.vire.code.behavior.entity.form.v2.behavior.file.BehaviorScriptFileEditRequest;
import com.vire.code.behavior.entity.form.v2.behavior.file.BehaviorScriptFileSaveRequest;
import com.vire.code.behavior.service.v2.IBehaviorScriptFileService;
import com.vire.code.entity.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * <p>
 * 行为树脚本文件表(未被引用的脚本)服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-05-12 10:24:53
 */
@RestController
@Api(tags = "行为树脚本文件表(未被引用的脚本)服务", value = "行为树脚本文件表(未被引用的脚本)服务")
@RequestMapping("/behavior-script-file")
@Validated
public class BehaviorScriptFileController {

    @Resource
    private IBehaviorScriptFileService behaviorScriptFileService;

    @PostMapping
    @ApiOperation(value = "创建行为树脚本文件表(未被引用的脚本)")
    public Result<Long> create(@Valid @RequestBody BehaviorScriptFileSaveRequest saveRequest) {
        return Result.success(behaviorScriptFileService.create(saveRequest));
    }

    @PutMapping
    @ApiOperation(value = "修改行为树脚本文件表(未被引用的脚本)")
    public Result<?> update(@Valid @RequestBody BehaviorScriptFileEditRequest editRequest) {
        behaviorScriptFileService.update(editRequest);
        return Result.success();
    }

//    @PostMapping("/move")
//    @ApiOperation(value = "移动文件/目录")
//    public Result<?> update(@Valid @RequestBody BehaviorScriptFileEditRequest editRequest) {
//        behaviorScriptFileService.update(editRequest);
//        return Result.success();
//    }

    @DeleteMapping
    @ApiOperation(value = "删除行为树脚本文件表(未被引用的脚本)")
    public Result<?> delete(@RequestParam(value = "id") Long id) {
        behaviorScriptFileService.delete(id);
        return Result.success();
    }
}
