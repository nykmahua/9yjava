package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.platform.EditPlatformParamForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.PlatformAddForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.PlatformSearchForm;
import com.vire.code.scenario.core.entity.vo.scenario.platform.PlatformVO;
import com.vire.code.scenario.core.service.IScenarioPlatformService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/platform")
@Validated
public class ScenarioPlatformController {

    @Resource
    private IScenarioPlatformService scenarioPlatformService;

    @GetMapping
    public Result<List<PlatformVO>> list(PlatformSearchForm platformSearchForm) {
        return Result.success(scenarioPlatformService.selectScenarioPlatformVOList(platformSearchForm));
    }

    @PostMapping
    public void save(PlatformAddForm platformAddForm) {
        scenarioPlatformService.saveScenarioPlatform(platformAddForm);
    }

    @PutMapping("/edit-platform-params")
    public void editPlatformParams(EditPlatformParamForm editPlatformParamForm) throws Exception {
        scenarioPlatformService.editPlatformParams(editPlatformParamForm);
    }


}
