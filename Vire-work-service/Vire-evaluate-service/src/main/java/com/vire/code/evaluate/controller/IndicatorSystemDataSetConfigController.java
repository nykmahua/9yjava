package com.vire.code.evaluate.controller;

import com.vire.code.base.common.ResultPage;
import com.vire.code.evaluate.entity.vo.IndicatorSystemDataSetConfigVo;
import com.vire.code.evaluate.entity.form.IndicatorSystemDataSetConfigSaveForm;
import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.service.IIndicatorSystemDataSetConfigService;
import com.vire.code.evaluate.service.impl.TrainingEvaluationAccess;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;


/**
 * <p>
 * 指标-数据集配置 前端控制器
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:47
 */
@RestController
@Api(tags = "任务配置", value = "任务配置")
@RequestMapping("/task-config")
public class IndicatorSystemDataSetConfigController {

    @Autowired
    private TrainingEvaluationAccess trainingEvaluationAccess;

    @Autowired
    private IIndicatorSystemDataSetConfigService configService;

    @GetMapping("/listAll")
    @ApiOperation("所有配置任务")
    public Result<ResultPage<IndicatorSystemDataSetConfigVo>> listAll(@RequestParam(required = false, defaultValue = "1") Long current,
                                                                      @RequestParam(required = false, defaultValue = "10") Long size) {
        return Result.success(configService.listAll(current, size));
    }

    // 表单提交
    @PostMapping("/save")
    @ApiOperation("保存配置")
    public Result<String> add(@Valid IndicatorSystemDataSetConfigSaveForm form) {
        configService.saveConfig(form);
        return Result.success("ok");
    }

    @PostMapping("/copy/{id}")
    @ApiOperation(value = "复制指标配置")
    public Result<String> copy(@PathVariable Integer id) {
        configService.copy(id);
        return Result.success("ok");
    }

    @PostMapping("/deleteById/{id}")
    @ApiOperation(value = "根据id删除任务配置")
    public Result<?> deleteById(@PathVariable Integer id) {
        //TODO 删除任务配置时，是否需要删除数据源？
        boolean ok = configService.del(id);
        if (ok) {
            return Result.success("ok");
        }
        return Result.fail("删除失败");
    }

    @PostMapping("/deleteByIds")
    @ApiOperation(value = "根据id批量删除任务配置")
    public Result<?> deleteByIds(@RequestBody List<Integer> ids) {
        if (ObjectUtils.isEmpty(ids)) {
            return Result.fail("请检查参数");
        }
        ids.forEach(trainingEvaluationAccess::requireConfigAccess);
        for (Integer id : ids) {
            configService.removeById(id);
        }
        return Result.success();
    }

    @PostMapping("/runConfigTaskAfter/{configId}")
    @ApiOperation("执行配置任务-事后评估")
    public Result<String> runEvaluate(@PathVariable Integer configId) {
        configService.runConfigTaskAfter(configId);
        return Result.success("ok");
    }

    @PostMapping("/export-word")
    @ApiOperation(value = "导出word")
    public void exportWord(@RequestParam(value = "recordId") Integer recordId,
                           @RequestParam(value = "files") MultipartFile[] files,
                           @RequestParam(value = "locale", defaultValue = "zh-CN") String locale,
                           @RequestParam(value = "translations", defaultValue = "{}") String translations,
                           HttpServletResponse response) throws Exception {
        configService.exportWord(recordId, files, locale, translations, response);
    }

    @PostMapping("/export-pdf")
    @ApiOperation(value = "导出PDF")
    public void exportPDF(@RequestParam(value = "recordId") Integer recordId,
                          @RequestParam(value = "files") MultipartFile[] files,
                          @RequestParam(value = "locale", defaultValue = "zh-CN") String locale,
                          @RequestParam(value = "translations", defaultValue = "{}") String translations,
                          HttpServletResponse response) throws Exception {
        configService.exportPDF(recordId, files, locale, translations, response);
    }

}
