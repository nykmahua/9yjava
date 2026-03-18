package com.vire.code.scenario.common.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.vire.code.base.entity.vo.PageResult;
import com.vire.code.base.entity.req.RecycleAddForm;
import com.vire.code.scenario.common.entity.form.RecycleSearchForm;
import com.vire.code.scenario.common.entity.vo.RecycleVo;
import com.vire.code.scenario.common.service.IRecycleService;
import com.vire.code.entity.vo.Result;
import com.vire.code.enums.SystemErrorType;
import com.vire.code.user_auth_starter.annotation.HasPermission;
import com.vire.code.user_auth_starter.constants.PermissionConstants;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/10/10 11:06
 */
@Api(tags = "回收站控制器")
@RestController
@RequestMapping("/recycle")
public class RecycleController {

    @Autowired
    private IRecycleService recycleService;

    /**
     * 搜索回收站记录
     *
     * @param form
     * @return
     */
    @ApiOperation(value = "获取回收站记录(分页)")
    @PostMapping("/search")
    @HasPermission(permission = PermissionConstants.RECYCLE)
    public Result<PageResult<RecycleVo>> search(@RequestBody @Validated RecycleSearchForm form) {
        PageResult<RecycleVo> result = recycleService.search(form);
        return Result.success(result);
    }

    @ApiOperation(value = "添加记录至回收站")
    @PostMapping("/add")
    public Result<?> add(@RequestBody @Validated RecycleAddForm form) {
        recycleService.add(form);
        return Result.success();
    }

    @ApiOperation(value = "清除记录")
    @PostMapping("/clear")
    public Result<?> clear(@RequestParam("id") Long recycleId) {
        recycleService.clear(recycleId);
        return Result.success();
    }

    @ApiOperation(value = "恢复记录")
    @PostMapping("/recover")
    public Result<?> recover(@RequestParam("id") Long recycleId) {
        recycleService.recover(recycleId);
        return Result.success();
    }

    @ApiOperation(value = "批量清除记录")
    @PostMapping("/batchClear")
    public Result<?> batchClear(@RequestBody List<Long> ids) {
        List<String> errorSourceName = recycleService.batchClear(ids);
        if (CollectionUtil.isNotEmpty(errorSourceName)) {
            String ap = "清除以下记录失败：[" +
                    String.join("，", errorSourceName) +
                    "]";
            return Result.fail(SystemErrorType.SYSTEM_ERROR, ap);
        }
        return Result.success();
    }

    @ApiOperation(value = "批量恢复记录")
    @PostMapping("/batchRecover")
    public Result<?> batchRecover(@RequestBody List<Long> ids) {
        List<String> errorSourceName = recycleService.batchRecover(ids);
        if (CollectionUtil.isNotEmpty(errorSourceName)) {
            String ap = "恢复以下记录失败：[" +
                    String.join("，", errorSourceName) +
                    "]";
            return Result.fail(SystemErrorType.SYSTEM_ERROR, ap);
        }
        return Result.success();
    }

    @ApiOperation(value = "清除所有记录")
    @PostMapping("/clearAll")
    @HasPermission(permission = PermissionConstants.RECYCLE_CLEAR)
    public Result<?> clearAll(@RequestParam("type") int type) {
        List<String> errorSourceName = recycleService.clearAll(type);
        if (CollectionUtil.isNotEmpty(errorSourceName)) {
            String ap = "清除以下记录失败：[" +
                    String.join("，", errorSourceName) +
                    "]";
            return Result.fail(SystemErrorType.SYSTEM_ERROR, ap);
        }
        return Result.success();
    }

    @ApiOperation(value = "恢复所有记录")
    @PostMapping("/recoverAll")
    @HasPermission(permission = PermissionConstants.RECYCLE_RECOVER)
    public Result<?> recoverAll(@RequestParam("type") int type) {
        List<String> errorSourceName = recycleService.recoverAll(type);
        if (CollectionUtil.isNotEmpty(errorSourceName)) {
            String ap = "恢复以下记录失败：[" +
                    String.join("，", errorSourceName) +
                    "]";
            return Result.fail(SystemErrorType.SYSTEM_ERROR, ap);
        }
        return Result.success();
    }
}
