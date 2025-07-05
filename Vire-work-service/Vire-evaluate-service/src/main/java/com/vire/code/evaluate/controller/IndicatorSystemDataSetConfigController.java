package com.vire.code.evaluate.controller;

import cn.hutool.core.date.DateUtil;
import com.vire.code.evaluate.consts.DataSetSourceType;
import com.vire.code.evaluate.entity.model.DataSetInfo;
import com.vire.code.evaluate.entity.model.IndicatorSystemDataSetConfig;
import com.vire.code.evaluate.entity.vo.IndicatorSystemDataSetConfigVo;
import com.vire.code.evaluate.entity.form.IndicatorSystemDataSetConfigSaveForm;
import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.service.IIndicatorSystemDataSetConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;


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
    private IIndicatorSystemDataSetConfigService configService;

    @GetMapping("/listAll")
    @ApiOperation("所有配置任务")
    public Result<List<IndicatorSystemDataSetConfigVo>> listAll() {
        return Result.success(configService.listAll());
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
        for (Integer id : ids) {
            boolean ok = configService.removeById(id);
            if (ok) {
                return Result.success("ok");
            }
            return Result.fail("删除失败");
        }
        return Result.success();
    }

    @PostMapping("/runConfigTaskAfter/{configId}")
    @ApiOperation("执行配置任务-事后评估")
    public Result<String> runEvaluate(@PathVariable Integer configId) {
        configService.runConfigTaskAfter(configId);
        return Result.success("ok");
    }

}
