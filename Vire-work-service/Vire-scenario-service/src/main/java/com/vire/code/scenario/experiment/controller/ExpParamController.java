package com.vire.code.scenario.experiment.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.experiment.entity.form.ExpParamCreateRequest;
import com.vire.code.scenario.experiment.entity.form.ExpParamModifyRequest;
import com.vire.code.scenario.experiment.entity.vo.ExpParamVo;
import com.vire.code.scenario.experiment.service.IExpParamService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/experiment/param")
@Api(value = "实验参数", tags = "实验参数")
public class ExpParamController {

    @Autowired
    private IExpParamService expParamService;

    @ApiOperation(value = "获取参数")
    @GetMapping()
    public Result<List<ExpParamVo>> getSchemes(@ApiParam(name = "schemeId", value = "方案ID", required = true)
                                               @RequestParam("schemeId") Long schemeId) {
        List<ExpParamVo> params = expParamService.getParams(schemeId);
        return Result.success(params);
    }

    @ApiOperation(value = "创建参数")
    @PostMapping()
    public Result<Long> create(@Valid @RequestBody ExpParamCreateRequest request) {
        long paramId = expParamService.create(request);
        return Result.success(paramId);
    }

    @ApiOperation(value = "修改参数")
    @PutMapping("/{id}")
    public Result<Void> modify(@PathVariable Long id, @Valid @RequestBody ExpParamModifyRequest request) {
        expParamService.modify(id, request);
        return Result.success();
    }

    @ApiOperation(value = "删除参数")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        expParamService.remove(id);
        return Result.success();
    }

}
