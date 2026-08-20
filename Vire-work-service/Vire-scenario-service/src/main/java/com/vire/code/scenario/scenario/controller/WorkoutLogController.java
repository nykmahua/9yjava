package com.vire.code.scenario.scenario.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.WorkoutLogDeleteRequest;
import com.vire.code.scenario.scenario.entity.form.WorkoutLogEditRequest;
import com.vire.code.scenario.scenario.entity.form.WorkoutLogSaveRequest;
import com.vire.code.scenario.scenario.entity.form.WorkoutLogSearchRequest;
import com.vire.code.scenario.scenario.entity.model.WorkoutLog;
import com.vire.code.scenario.scenario.entity.vo.WorkoutLogInfoVO;
import com.vire.code.scenario.scenario.entity.vo.WorkoutLogVO;
import com.vire.code.scenario.scenario.service.IWorkoutLogService;
import com.vire.code.utils.BaseUtils;
import com.vire.code.base.feign.entity.form.EvaluationReplayImportRequest;
import com.vire.code.base.utils.LoginUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 训练记录服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-07-18 15:57:59
 */
@RestController
@Api(tags = "训练记录服务", value = "训练记录服务")
@RequestMapping("/workout-log")
@Validated
public class WorkoutLogController {

    @Resource
    private IWorkoutLogService workoutLogService;

    @GetMapping("/page")
    @ApiOperation(value = "获取训练记录列表-分页")
    public Result<Page<WorkoutLogVO>> selectPage(Page<WorkoutLog> page,WorkoutLogSearchRequest searchRequest) {
        return Result.success(workoutLogService.selectPage(page,searchRequest));
    }

    @GetMapping
    @ApiOperation(value = "获取训练记录列表")
    public Result<List<WorkoutLogVO>> list(WorkoutLogSearchRequest searchRequest) {
        List<WorkoutLogVO> workoutLogList = workoutLogService.list(searchRequest);
        return Result.success(workoutLogList);
    }

    @GetMapping("/get-info")
    @ApiOperation(value = "获取训练记录")
    public Result<WorkoutLogInfoVO> getInfo(@ApiParam(value = "训练记录ID") @RequestParam(value = "id") Long id) {
        WorkoutLogInfoVO workoutLog = workoutLogService.getInfo(id);
        return Result.success(workoutLog);
    }

    @PostMapping
    @ApiOperation(value = "创建训练记录")
    public Result<Long> create(@Valid @RequestBody WorkoutLogSaveRequest saveRequest) {
        return Result.success( workoutLogService.create(saveRequest));
    }

    @PutMapping
    @ApiOperation(value = "修改训练记录")
    public Result<?> update(@Valid @RequestBody WorkoutLogEditRequest editRequest) {
        workoutLogService.update(editRequest);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除训练记录")
    public Result<?> delete(@RequestParam(value = "id") Long id) {
        workoutLogService.delete(id);
        return Result.success();
    }

    @DeleteMapping("/delete-batch")
    @ApiOperation(value = "批量删除训练记录")
    public Result<?> deleteBatch(@Valid @RequestBody WorkoutLogDeleteRequest deleteRequest) {
        workoutLogService.deleteBatch(deleteRequest);
        return Result.success();
    }

    @PostMapping("/getWorkoutLogByUniqueIds")
    @ApiOperation(value = "创建训练记录")
    public Result<List<WorkoutLog>> getWorkoutLogByUniqueIds(@RequestBody List<String> uniqueIds) {
        return Result.success(workoutLogService.list(
                new QueryWrapper<WorkoutLog>().lambda()
                        .in(BaseUtils.isNotEmpty(uniqueIds), WorkoutLog::getUniqueId, uniqueIds)));
    }

    @PostMapping("/import-evaluation-replay")
    @ApiOperation(value = "导入训练评估关联的回放记录")
    public Result<Long> importEvaluationReplay(@RequestBody EvaluationReplayImportRequest request) {
        return Result.success(workoutLogService.importEvaluationReplay(request, LoginUtil.currentUserId()));
    }

    @PostMapping("/delete-evaluation-replay")
    @ApiOperation(value = "清理训练评估导入失败时创建的回放记录")
    public Result<Void> deleteEvaluationReplay(@RequestParam Long replayId) {
        workoutLogService.deleteEvaluationReplay(replayId);
        return Result.success();
    }

}
