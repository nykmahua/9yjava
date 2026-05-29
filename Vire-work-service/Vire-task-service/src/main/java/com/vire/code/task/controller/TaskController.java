package com.vire.code.task.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.vire.code.base.entity.form.TaskMForm;
import com.vire.code.base.entity.form.TaskResultNotifyForm;
import com.vire.code.base.entity.vo.ResultPage;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.task.entity.dto.TaskMDeleteForm;
import com.vire.code.task.entity.form.ExperimentBatchQueryForm;
import com.vire.code.task.entity.form.SimpleSetTaskAddForm;
import com.vire.code.task.entity.form.TaskQueryForm;
import com.vire.code.task.entity.model.Task;
import com.vire.code.task.entity.vo.TaskMVo;
import com.vire.code.task.entity.vo.TaskVo;
import com.vire.code.task.service.ITaskMService;
import com.vire.code.task.service.ITaskService;
import com.vire.code.user_auth_starter.annotation.HasPermission;
import com.vire.code.user_auth_starter.annotation.NoLogin;
import com.vire.code.user_auth_starter.constants.PermissionConstants;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Objects;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/12 10:45
 */
@RestController
@RequestMapping("/task")
@Slf4j
@Api(value = "任务管理", tags = "任务管理")
public class TaskController {
    @Autowired
    private ITaskService taskService;

    @Autowired
    private ITaskMService taskMService;

    /**
     * 运行大样本试验任务
     *
     * @return
     */
    @ApiOperation(value = "大样本试验方案批量运行")
    @PostMapping("/runDesignTask")
    public Result<List<Long>> runDesignTask(@RequestBody SimpleSetTaskAddForm simpleSetTaskAddForm) {
        List<Long> taskIds = taskMService.runDesignTask(simpleSetTaskAddForm);
        return Result.success(taskIds);
    }

    @ApiOperation(value = "任务列表")
    @PostMapping("/list")
    @HasPermission(permission = PermissionConstants.TASK_LIST)
    public Result<ResultPage<TaskVo>> list(@RequestBody @Validated TaskQueryForm taskQueryForm) {
        return Result.success(taskService.list(taskQueryForm));
    }

    @ApiOperation(value = "任务详情")
    @GetMapping("/detail")
    @NoLogin//禁用登录校验
    public Result<TaskVo> detail(@RequestParam(value = "id", required = false) Long id,
                                 @RequestParam(value = "uuid", required = false) String uuid) {
        Task task = null;
        if (id != null) {
            task = taskService.getById(id);
        } else if (uuid != null) {
            task = taskService.getOne(Wrappers.<Task>lambdaQuery().eq(Task::getUuid, uuid));
        }
        if (Objects.isNull(task)) {
            throw new ServiceException("任务不存在");
        }
        return Result.success(BeanUtil.copyProperties(task, TaskVo.class));
    }

    @ApiOperation(value = "删除任务")
    @DeleteMapping("/deleteBatch")
    @HasPermission(permission = PermissionConstants.TASK_DEL)
    public Result<?> deleteBatch(@RequestBody List<Long> ids) {
        taskService.deleteBatch(ids);
        return Result.success();
    }

    @ApiOperation(value = "任务结束通知")
    @PostMapping("/notify")
    @NoLogin
    public Result<?> notify(@RequestBody @Validated TaskResultNotifyForm taskResultNotifyForm) {
        taskService.notify(taskResultNotifyForm);
        return Result.success();
    }

    @ApiOperation(value = "任务暂停")
    @PostMapping("/pause")
    public Result<?> pause(@RequestParam("id") Long id) {
        taskService.pause(id);
        return Result.success();
    }

    @ApiOperation(value = "任务恢复")
    @PostMapping("/resume")
    public Result<?> resume(@RequestParam("id") Long id) {
        taskService.resume(id);
        return Result.success();
    }

    @ApiOperation(value = "任务终止")
    @PostMapping("/terminate")
    public Result<?> terminate(@RequestParam("id") Long id) {
        taskService.terminate(id);
        return Result.success();
    }

    @ApiOperation(value = "任务重置")
    @PostMapping("/reset")
    public Result<?> reset(@RequestParam("id") Long id) {
        taskService.reset(id);
        return Result.success();
    }

    @ApiOperation(value = "设置倍率")
    @PostMapping("/setClockRate")
    public Result<?> setClockRate(@RequestParam("id") Long id, @RequestParam("rate") Double rate) {
        taskService.setClockRate(id, rate);
        return Result.success();
    }

    @ApiOperation(value = "大样本试验方案批次列表")
    @PostMapping("/experimentBatchList")
    @HasPermission(permission = PermissionConstants.TASK_EXPERIMENT_LIST)
    public Result<List<TaskMVo>> experimentBatchList(@RequestBody ExperimentBatchQueryForm queryForm) {
        return Result.success(taskMService.experimentBatchList(queryForm));
    }

    /**
     * @param id 批次ID
     * @return
     */
    @ApiOperation(value = "删除大样本试验方案批次")
    @DeleteMapping(value = "/removeExperimentBatch")
    @HasPermission(permission = PermissionConstants.TASK_EXPERIMENT_DEL)
    public Result<?> removeExperimentBatch(@RequestParam Long id) {
        taskMService.removeExperimentBatch(id);
        return Result.success();
    }

    @ApiOperation(value = "批量删除大样本试验方案批次")
    @DeleteMapping(value = "/removeBatchExperimentBatch")
    @HasPermission(permission = PermissionConstants.TASK_EXPERIMENT_DEL)
    public Result<?> removeBatchExperimentBatch(@RequestBody @Valid TaskMDeleteForm taskMDeleteForm) {
        taskMService.removeBatchExperimentBatch(taskMDeleteForm);
        return Result.success();
    }

    @GetMapping(value = "/getTaskMDataByBatchId")
    @NoLogin//禁用登录校验
    public Result<?> getTaskMDataByBatchId(@RequestParam String batchId) {
        return Result.success(taskMService.getTaskMDataByBatchId(batchId));
    }

    @GetMapping(value = "/getTaskMDataBySimpleSetId")
    @NoLogin//禁用登录校验
    public Result<?> getTaskMDataBySimpleSetId(@RequestParam Long simpleSetId) {
        return Result.success(taskMService.getTaskMDataBySimpleSetId(simpleSetId));
    }

    @GetMapping("/get-task-m")
    public Result<?> getTaskM(@RequestParam(value = "simpleSetId") Long simpleSetId) {
        return Result.success(taskMService.getTaskM(simpleSetId));
    }

}
