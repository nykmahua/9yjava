package com.vire.code.scenario.module.controller;

import com.vire.code.base.entity.vo.ModelVO;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.service.IInnerModelService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Slf4j
@RestController
@RequestMapping("/inner-model")
@Api(tags = "模型库-内部使用", value = "模型库-内部使用")
public class InnerModelController {

    @Resource
    private IInnerModelService innerModelService;

    @GetMapping
    @ApiOperation(value = "获取所有模型数据")
    public Result<ModelVO> list() {
        return Result.success(innerModelService.getModelAll());
    }
}
