package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.ScenarioCommentCreateRequest;
import com.vire.code.scenario.scenario.entity.form.ScenarioCommentModifyRequest;
import com.vire.code.scenario.scenario.entity.vo.ScenarioCommentVo;
import com.vire.code.scenario.scenario.service.IScenarioCommentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 想定评论服务
 * </p>
 *
 * @author hfs@vire.cn
 * @date 2026-03-27 09:28:56
 */
@RestController
@Api(tags = "想定评论服务", value = "想定评论服务")
@RequestMapping("/scenario-comment")
public class ScenarioCommentController {

    @Autowired
    private IScenarioCommentService scenarioCommentService;

    @GetMapping("")
    @ApiOperation(value = "获取想定评论列表", notes = "获取想定评论列表")
    public Result<List<ScenarioCommentVo>> getList(@ApiParam(value = "想定ID") @RequestParam Long scenarioId) {
        List<ScenarioCommentVo> scenarioCommentList = scenarioCommentService.getList(scenarioId);
        return Result.success(scenarioCommentList);
    }

    @PostMapping("")
    @ApiOperation(value = "创建想定评论")
    public Result<Long> create(@Validated @RequestBody ScenarioCommentCreateRequest request) {
        Long id = scenarioCommentService.create(request);
        return Result.success(id);
    }

    @PutMapping("/{id}")
    @ApiOperation(value = "修改想定评论")
    public Result<?> modify(@ApiParam(value = "想定评论ID") @PathVariable long id,
                            @Validated @RequestBody ScenarioCommentModifyRequest request) {
        scenarioCommentService.modify(id, request);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @ApiOperation(value = "删除想定评论")
    public Result<?> remove(@ApiParam(value = "想定评论ID") @PathVariable long id) {
        scenarioCommentService.remove(id);
        return Result.success();
    }

}
