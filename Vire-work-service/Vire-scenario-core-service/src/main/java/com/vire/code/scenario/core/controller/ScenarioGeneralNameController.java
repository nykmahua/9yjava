package com.vire.code.scenario.core.controller;

import com.vire.code.scenario.core.entity.form.common.general.GeneralBusinessNameForm;
import com.vire.code.scenario.core.enums.BusinessTypeEnum;
import com.vire.code.scenario.core.service.IGeneralBusinessNameRecordService;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import io.swagger.annotations.Api;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Api(tags = "想定平台名称服务类", value = "想定平台名称服务类")
@RequestMapping("/scenario-platform-name")
@Validated
public class ScenarioGeneralNameController extends AbstractGeneralBusinessNameRecordController{

    private final ScenarioCache scenarioCache;

    protected ScenarioGeneralNameController(IGeneralBusinessNameRecordService generalBusinessNameRecordService, ScenarioCache scenarioCache) {
        super(generalBusinessNameRecordService);
        this.scenarioCache = scenarioCache;
    }

    @Override
    protected void initial(GeneralBusinessNameForm generalBusinessNameForm) {
        Long versionId = scenarioCache.getCurrentVersionId(generalBusinessNameForm.getBusinessId());
        generalBusinessNameForm.setVersionId(versionId);
    }

    @Override
    protected BusinessTypeEnum getBusinessTypeEnum() {
        return BusinessTypeEnum.SCENARIO;
    }
}
