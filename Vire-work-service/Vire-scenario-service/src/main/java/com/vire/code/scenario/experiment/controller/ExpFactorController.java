package com.vire.code.scenario.experiment.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.experiment.entity.form.ExpFactorCreateRequest;
import com.vire.code.scenario.experiment.entity.form.ExpFactorModifyRequest;
import com.vire.code.scenario.experiment.entity.vo.ExpFactorVo;
import com.vire.code.scenario.experiment.service.IExpFactorService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/experiment/factor")
@Api(value = "实验因子", tags = "实验因子")
public class ExpFactorController {

    @Autowired
    private IExpFactorService expFactorService;

    @ApiOperation(value = "获取因子")
    @GetMapping()
    public Result<List<ExpFactorVo>> getSchemes(@ApiParam(name = "schemeId", value = "方案ID", required = true)
                                                @RequestParam("schemeId") Long schemeId) {
        List<ExpFactorVo> factors = expFactorService.getFactors(schemeId);
        return Result.success(factors);
    }

    @ApiOperation(value = "创建因子")
    @PostMapping()
    public Result<Long> create(@Valid @RequestBody ExpFactorCreateRequest request) {
        long factorId = expFactorService.create(request);
        return Result.success(factorId);
    }

    @ApiOperation(value = "修改因子")
    @PutMapping("/{id}")
    public Result<Void> modify(@PathVariable Long id, @Valid @RequestBody ExpFactorModifyRequest request) {
        expFactorService.modify(id, request);
        return Result.success();
    }

    @ApiOperation(value = "删除因子")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        expFactorService.remove(id);
        return Result.success();
    }

}
