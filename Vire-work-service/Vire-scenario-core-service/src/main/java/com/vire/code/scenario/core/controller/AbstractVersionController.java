package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.aware.BusinessAware;
import com.vire.code.scenario.core.entity.form.common.version.VersionAddForm;
import com.vire.code.scenario.core.entity.form.common.version.VersionEditForm;
import com.vire.code.scenario.core.entity.form.common.version.VersionSearchForm;
import com.vire.code.scenario.core.entity.vo.version.VersionVO;
import com.vire.code.scenario.core.service.IVersionService;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;


import javax.validation.Valid;
import java.util.List;

/**
 *
 * 版本抽象类
 *
 * @author xuek@vire.cn
 * @date 2025-12-23 09:44:38
 */
public abstract class AbstractVersionController {

    private final IVersionService versionService;

    public AbstractVersionController(IVersionService versionService) {
        this.versionService = versionService;
    }

    @GetMapping
    @ApiOperation(value = "获取版本列表")
    public Result<List<VersionVO>> list(VersionSearchForm versionSearchForm) {
        initialBusiness(versionSearchForm);
        return Result.success(versionService.selectVersionVOList(versionSearchForm));
    }

    @PostMapping
    @ApiOperation(value = "保存版本")
    public Result<Void> save(@Valid @RequestBody VersionAddForm versionAddForm) {
        initialBusiness(versionAddForm);
        versionService.save(versionAddForm);
        return Result.success();
    }

    @PutMapping
    @ApiOperation(value = "编辑版本")
    public Result<Void> edit(@Valid @RequestBody VersionEditForm versionEditForm) {
        initialBusiness(versionEditForm);
        versionService.edit(versionEditForm);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除版本")
    public Result<Void> delete(@RequestParam(value = "id")Long id) {
        versionService.delete(id);
        return Result.success();
    }

    protected abstract void initialBusiness(BusinessAware form);

}
