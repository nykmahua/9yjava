package com.vire.code.scenario.module.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.model.PlatComponentInternalLinkAddForm;
import com.vire.code.scenario.module.service.IPlatComponentInternalLinkService;
import io.swagger.annotations.Api;

import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;


/**
 * <p>
 * 组件内部总线表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-19 17:29:21
 */
@RestController
@Api(tags = "组件内部总线表服务", value = "组件内部总线表服务")
@RequestMapping("/plat-component-internal-link")
@Validated
public class PlatComponentInternalLinkController {

    @Resource
    private IPlatComponentInternalLinkService platComponentInternalLinkService;

    @PostMapping
    @ApiOperation(value = "保存内部总线数据")
    public Result<?> create(@Valid @RequestBody PlatComponentInternalLinkAddForm platComponentInternalLinkAddForm) {
        platComponentInternalLinkService.create(platComponentInternalLinkAddForm);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除内部总线数据")
    public Result<?> delete(@Valid @RequestBody PlatComponentInternalLinkAddForm platComponentInternalLinkAddForm) {
        platComponentInternalLinkService.delete(platComponentInternalLinkAddForm);
        return Result.success();
    }
}
