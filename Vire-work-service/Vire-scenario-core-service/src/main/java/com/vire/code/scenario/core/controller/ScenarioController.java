package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.constans.CommConstants;
import com.vire.code.scenario.core.entity.form.scenario.scenario.ScenarioAddForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.ScenarioEditForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.ScenarioSearchForm;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.ScenarioVO;
import com.vire.code.scenario.core.service.IScenarioService;
import com.vire.code.scenario.core.service.facade.ScenarioFacade;
import io.swagger.annotations.Api;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 仿真想定表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-23 09:01:08
 */
@RestController
@Api(tags = "仿真想定表服务", value = "仿真想定表服务")
@RequestMapping("/scenario")
@Validated
public class ScenarioController {

    @Resource
    private IScenarioService scenarioService;

    @Resource
    private ScenarioFacade scenarioFacade;

    @GetMapping
    public Result<List<ScenarioVO>> list(ScenarioSearchForm scenarioSearchForm) {
        return Result.success(scenarioService.selectScenarioVOList(scenarioSearchForm));
    }

    @PostMapping
    public Result<Void> save(@Valid @RequestBody ScenarioAddForm scenarioAddForm) {
        scenarioAddForm.setIsCase(CommConstants.IS_CASE_NO);
        scenarioFacade.saveScenario(scenarioAddForm);
        return Result.success();
    }

    @PutMapping
    public Result<Void> edit(@Valid @RequestBody ScenarioEditForm scenarioEditForm) {
        scenarioEditForm.setIsCase(CommConstants.IS_CASE_NO);
        scenarioService.editScenario(scenarioEditForm);
        return Result.success();
    }

    @DeleteMapping
    public Result<Void> delete(@RequestParam(value = "id")Long scenarioId) {
        scenarioService.deleteScenario(scenarioId);
        return Result.success();
    }
}
