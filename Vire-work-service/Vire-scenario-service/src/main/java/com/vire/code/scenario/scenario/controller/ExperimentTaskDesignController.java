package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.ExperimentTaskDesignCreateRequest;
import com.vire.code.scenario.scenario.entity.form.ExperimentTaskDesignModifyRequest;
import com.vire.code.scenario.scenario.entity.vo.ExperimentTaskDesignVo;
import com.vire.code.scenario.scenario.service.IExperimentTaskDesignService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 想定实验任务-设计服务
 * </p>
 *
 * @author hfs@vire.cn
 * @date 2026-03-30 14:38:50
 */
@RestController
@Api(tags = "想定实验任务-设计服务", value = "想定实验任务-设计服务")
@RequestMapping("/experiment-task-design")
public class ExperimentTaskDesignController {

    @Autowired
    private IExperimentTaskDesignService experimentTaskDesignService;

    @GetMapping("")
    @ApiOperation(value = "获取想定实验任务-设计列表", notes = "获取想定实验任务-设计列表")
    public Result<List<ExperimentTaskDesignVo>> getList() {
        List<ExperimentTaskDesignVo> experimentTaskDesignList = experimentTaskDesignService.getList();
        return Result.success(experimentTaskDesignList);
    }

    @GetMapping("/{id}")
    @ApiOperation(value = "获取想定实验任务-设计", notes = "根据想定ID获取想定实验任务-设计")
    public Result<ExperimentTaskDesignVo> getById(@ApiParam(value = "想定实验任务-设计ID") @PathVariable long id) {
        ExperimentTaskDesignVo experimentTaskDesign = experimentTaskDesignService.getById(id);
        return Result.success(experimentTaskDesign);
    }

    @PostMapping("")
    @ApiOperation(value = "创建想定实验任务-设计")
    public Result<Long> create(@Validated @RequestBody ExperimentTaskDesignCreateRequest request) {
        Long id = experimentTaskDesignService.create(request);
        return Result.success(id);
    }

    @PutMapping("/{id}")
    @ApiOperation(value = "修改想定实验任务-设计")
    public Result<?> modify(@ApiParam(value = "想定实验任务-设计ID") @PathVariable long id,
                            @Validated @RequestBody ExperimentTaskDesignModifyRequest request) {
        experimentTaskDesignService.modify(id, request);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @ApiOperation(value = "删除想定实验任务-设计")
    public Result<?> remove(@ApiParam(value = "想定实验任务-设计ID") @PathVariable long id) {
        experimentTaskDesignService.remove(id);
        return Result.success();
    }

}
