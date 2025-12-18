package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.ChainCommandCreateRequest;
import com.vire.code.scenario.scenario.entity.form.ChainCommandModifyRequest;
import com.vire.code.scenario.scenario.entity.vo.ChainCommandVo;
import com.vire.code.scenario.scenario.service.IChainCommandService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 指挥链表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-17 15:01:36
 */
@RestController
@Api(tags = "指挥链表服务", value = "指挥链表服务")
@RequestMapping("/chain-command")
public class ChainCommandController {

    @Autowired
    private IChainCommandService chainCommandService;

    @GetMapping("")
    @ApiOperation(value = "获取指挥链表列表", notes = "获取指挥链表列表")
    public Result<List<ChainCommandVo>> getList() {
        List<ChainCommandVo> chainCommandList = chainCommandService.getList();
        return Result.success(chainCommandList);
    }

    @GetMapping("/{id}")
    @ApiOperation(value = "获取指挥链表", notes = "根据想定ID获取指挥链表")
    public Result<ChainCommandVo> getById(@ApiParam(value = "指挥链表ID") @PathVariable long id) {
        ChainCommandVo chainCommand = chainCommandService.getById(id);
        return Result.success(chainCommand);
    }

    @PostMapping("")
    @ApiOperation(value = "创建指挥链表")
    public Result<Long> create(@Validated @RequestBody ChainCommandCreateRequest request) {
        Long id = chainCommandService.create(request);
        return Result.success(id);
    }

    @PutMapping("/{id}")
    @ApiOperation(value = "修改指挥链表")
    public Result<?> modify(@ApiParam(value = "指挥链表ID") @PathVariable long id,
                            @Validated @RequestBody ChainCommandModifyRequest request) {
        chainCommandService.modify(id, request);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @ApiOperation(value = "删除指挥链表")
    public Result<?> remove(@ApiParam(value = "指挥链表ID") @PathVariable long id) {
        chainCommandService.remove(id);
        return Result.success();
    }

}
