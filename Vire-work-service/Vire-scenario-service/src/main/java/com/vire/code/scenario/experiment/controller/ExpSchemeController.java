package com.vire.code.scenario.experiment.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.experiment.entity.form.ExpSchemeCreateRequest;
import com.vire.code.scenario.experiment.entity.form.ExpSchemeModifyRequest;
import com.vire.code.scenario.experiment.entity.vo.ExpSchemeVo;
import com.vire.code.scenario.experiment.service.IExpSchemeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/experiment/scheme")
@Api(value = "实验方案", tags = "实验方案")
public class ExpSchemeController {

    @Autowired
    private IExpSchemeService expSchemeService;

    @ApiOperation(value = "获取方案")
    @GetMapping()
    public Result<List<ExpSchemeVo>> getSchemes(@RequestParam(required = false) String keyword) {
        List<ExpSchemeVo> schemes = expSchemeService.getSchemes(keyword);
        return Result.success(schemes);
    }

    @ApiOperation(value = "创建方案")
    @PostMapping()
    public Result<Long> create(@Valid @RequestBody ExpSchemeCreateRequest request) {
        long schemeId = expSchemeService.create(request);
        return Result.success(schemeId);
    }

    @ApiOperation(value = "修改方案")
    @PutMapping("/{id}")
    public Result<Void> modify(@PathVariable Long id, @Valid @RequestBody ExpSchemeModifyRequest request) {
        expSchemeService.modify(id, request);
        return Result.success();
    }

    @ApiOperation(value = "删除方案")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        expSchemeService.remove(id);
        return Result.success();
    }

}
