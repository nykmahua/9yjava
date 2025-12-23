package com.vire.code.scenario.core.controller;


import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformComponentPropertyAddForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformComponentPropertyEditForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformComponentPropertySearchForm;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformComponentPropertyVO;
import com.vire.code.scenario.core.service.IScenarioPlatformComponentPropertyService;
import io.swagger.annotations.Api;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;


/**
 * <p>
 * 平台组件属性表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-22 14:57:05
 */
@RestController
@Api(tags = "平台组件属性表服务", value = "平台组件属性表服务")
@RequestMapping("/scenario-platform-component-property")
@Validated
public class ScenarioPlatformComponentPropertyController {

    @Resource
    private IScenarioPlatformComponentPropertyService platformComponentPropertyService;

    @GetMapping
    public Result<List<ScenarioPlatformComponentPropertyVO>> list(ScenarioPlatformComponentPropertySearchForm platformComponentPropertySearchForm) {
        return Result.success(platformComponentPropertyService.selectPlatformComponentPropertyVOList(platformComponentPropertySearchForm));
    }

    @PostMapping
    public Result<Void> save(@Valid @RequestBody ScenarioPlatformComponentPropertyAddForm platformComponentPropertyAddForm) {
        platformComponentPropertyService.savePlatformComponentProperty(platformComponentPropertyAddForm);
        return Result.success();
    }

    @PutMapping
    public Result<Void> edit(@Valid @RequestBody ScenarioPlatformComponentPropertyEditForm platformComponentPropertyEditForm) {
        platformComponentPropertyService.editPlatformComponentProperty(platformComponentPropertyEditForm);
        return Result.success();
    }

    @DeleteMapping
    public Result<Void> delete(@RequestParam(value = "id") Long id) {
        platformComponentPropertyService.delete(id);
        return Result.success();
    }
}
