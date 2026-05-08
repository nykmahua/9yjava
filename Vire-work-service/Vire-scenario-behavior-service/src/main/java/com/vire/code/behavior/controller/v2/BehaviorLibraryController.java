package com.vire.code.behavior.controller.v2;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.behavior.entity.form.v2.behavior.group.BehaviorGroupSaveRequest;
import com.vire.code.behavior.entity.form.v2.behavior.library.*;
import com.vire.code.behavior.entity.model.v2.BehaviorLibrary;
import com.vire.code.behavior.entity.vo.v2.behavior.library.BehaviorLibraryInfoVO;
import com.vire.code.behavior.entity.vo.v2.behavior.library.BehaviorLibraryVO;
import com.vire.code.behavior.service.v2.BehaviorFacade;
import com.vire.code.behavior.service.v2.IBehaviorLibraryService;
import com.vire.code.entity.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

/**
 * <p>
 * 行为库服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-09 17:19:47
 */
@RestController
@Api(tags = "行为库服务", value = "行为库服务")
@RequestMapping("/behavior-library")
@Validated
public class BehaviorLibraryController {

    @Resource
    private IBehaviorLibraryService behaviorLibraryService;

    @Resource
    private BehaviorFacade behaviorFacade;

    @GetMapping("/get-info")
    @ApiOperation(value = "获取行为库")
    public Result<BehaviorLibraryInfoVO> getInfo(@ApiParam(value = "行为库ID") @RequestParam(value = "id") Long id) {
        BehaviorLibraryInfoVO behaviorLibrary = behaviorLibraryService.getInfo(id);
        return Result.success(behaviorLibrary);
    }

    @PostMapping
    @ApiOperation(value = "创建行为库")
    public Result<Long> create(@Valid @RequestBody BehaviorLibrarySaveRequest saveRequest) {
        return Result.success(behaviorLibraryService.create(saveRequest));
    }

    @PutMapping
    @ApiOperation(value = "修改行为库")
    public Result<?> update(@Valid @RequestBody BehaviorLibraryEditRequest editRequest) {
        behaviorLibraryService.update(editRequest);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除行为库")
    public Result<?> delete(@RequestParam(value = "id") Long id) {
        behaviorLibraryService.delete(id);
        return Result.success();
    }

    @PostMapping("/import-behavior")
    @ApiOperation(value = "导入行为")
    public Result<?> importBehavior(@Valid BehaviorLibraryImportRequest importRequest) throws Exception {
        behaviorFacade.importBehavior(importRequest);
        return Result.success();
    }

}
