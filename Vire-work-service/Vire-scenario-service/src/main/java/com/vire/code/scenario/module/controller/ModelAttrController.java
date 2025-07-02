package com.vire.code.scenario.module.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.vo.ModelAttrVo;
import com.vire.code.scenario.module.service.IModelAttrService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/model-attr")
@Api(value = "模型属性", tags = "模型属性")
public class ModelAttrController {

    @Resource
    private IModelAttrService modelAttrService;

    @ApiOperation(value = "获取所有模型属性")
    @GetMapping("/listAll")
    public Result<List<ModelAttrVo>> listAll() {
        return Result.success(modelAttrService.listAll());
    }

}
