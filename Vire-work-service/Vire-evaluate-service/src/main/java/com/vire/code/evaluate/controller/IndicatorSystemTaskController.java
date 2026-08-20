package com.vire.code.evaluate.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.entity.model.IndicatorSystemTask;
import com.vire.code.evaluate.entity.form.IndicatorSystemTaskSearchRequest;
import com.vire.code.evaluate.entity.form.IndicatorSystemTaskSaveRequest;
import com.vire.code.evaluate.entity.form.IndicatorSystemTaskEditRequest;
import com.vire.code.evaluate.entity.form.IndicatorSystemTaskDeleteRequest;
import com.vire.code.evaluate.entity.form.IndicatorSystemTaskExportRequest;
import com.vire.code.evaluate.entity.vo.IndicatorSystemTaskVO;
import com.vire.code.evaluate.entity.vo.IndicatorSystemTaskInfoVO;
import com.vire.code.evaluate.service.IIndicatorSystemTaskService;
import com.vire.code.evaluate.service.ITrainingEvaluationArchiveService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;
import javax.validation.Valid;
import javax.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;

/**
 * <p>
 * 教员评估任务表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-07-23 17:48:45
 */
@RestController
@Api(tags = "教员评估任务表服务", value = "教员评估任务表服务")
@RequestMapping("/indicator-system-task")
@Validated
public class IndicatorSystemTaskController {

    @Resource
    private IIndicatorSystemTaskService indicatorSystemTaskService;

    @Resource
    private ITrainingEvaluationArchiveService trainingEvaluationArchiveService;

    @GetMapping("/page")
    @ApiOperation(value = "获取教员评估任务表列表-分页")
    public Result<Page<IndicatorSystemTaskVO>> selectPage(Page<IndicatorSystemTask> page,IndicatorSystemTaskSearchRequest searchRequest) {
        return Result.success(indicatorSystemTaskService.selectPage(page,searchRequest));
    }

    @GetMapping
    @ApiOperation(value = "获取教员评估任务表列表")
    public Result<List<IndicatorSystemTaskVO>> list(IndicatorSystemTaskSearchRequest searchRequest) {
        List<IndicatorSystemTaskVO> indicatorSystemTaskList = indicatorSystemTaskService.list(searchRequest);
        return Result.success(indicatorSystemTaskList);
    }

    @GetMapping("/get-info")
    @ApiOperation(value = "获取教员评估任务表")
    public Result<IndicatorSystemTaskInfoVO> getInfo(@ApiParam(value = "教员评估任务表ID") @RequestParam(value = "id") Long id) {
        IndicatorSystemTaskInfoVO indicatorSystemTask = indicatorSystemTaskService.getInfo(id);
        return Result.success(indicatorSystemTask);
    }

    @PostMapping
    @ApiOperation(value = "创建教员评估任务表")
    public Result<Long> create(@Valid @RequestBody IndicatorSystemTaskSaveRequest saveRequest) {
        return Result.success( indicatorSystemTaskService.create(saveRequest));
    }

    @PutMapping
    @ApiOperation(value = "修改教员评估任务表")
    public Result<?> update(@Valid @RequestBody IndicatorSystemTaskEditRequest editRequest) {
        indicatorSystemTaskService.update(editRequest);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除教员评估任务表")
    public Result<?> delete(@RequestParam(value = "id") Long id) {
        indicatorSystemTaskService.delete(id);
        return Result.success();
    }

    @DeleteMapping("/delete-batch")
    @ApiOperation(value = "批量删除教员评估任务表")
    public Result<?> deleteBatch(@Valid @RequestBody IndicatorSystemTaskDeleteRequest deleteRequest) {
        indicatorSystemTaskService.deleteBatch(deleteRequest);
        return Result.success();
    }

    @PostMapping("/delete-by-record-ids")
    @ApiOperation(value = "根据回放记录ID批量删除评估任务")
    public Result<Void> deleteByRecordIds(@RequestBody List<Long> recordIds) {
        indicatorSystemTaskService.deleteByRecordIds(recordIds);
        return Result.success();
    }

    @PostMapping("/runTask/{taskId}")
    @ApiOperation("执行评估任务")
    public Result<String> runEvaluate(@PathVariable Integer taskId) {
        indicatorSystemTaskService.runEvaluate(taskId);
        return Result.success("ok");
    }

    @PostMapping("/export")
    @ApiOperation("导出训练评估及其完整依赖")
    public void exportArchive(@Valid @RequestBody IndicatorSystemTaskExportRequest request,
                              HttpServletResponse response) {
        trainingEvaluationArchiveService.exportArchive(request, response);
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ApiOperation("导入训练评估及其完整依赖")
    public Result<List<Long>> importArchive(@RequestPart("file") MultipartFile file) {
        return Result.success(trainingEvaluationArchiveService.importArchive(file));
    }

}
