package com.vire.code.scenario.core.controller;

import com.vire.code.scenario.core.aware.BusinessAware;
import com.vire.code.scenario.core.enums.VersionBusinessTypeEnum;
import com.vire.code.scenario.core.service.IVersionService;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * 想定版本服务类
 *
 * @author xuek@vire.cn
 * @date 2025-12-23 09:44:38
 */

@RestController
@Api(tags = "仿真想定版本服务", value = "仿真想定版本服务")
@RequestMapping("/scenario-version")
@Validated
public class ScenarioVersionController extends AbstractVersionController{


    public ScenarioVersionController(@Qualifier("scenarioFacade") IVersionService versionService) {
        super(versionService);
    }

    @Override
    protected void initialBusiness(BusinessAware form) {
        form.setBusinessType(VersionBusinessTypeEnum.SCENARIO.getBusinessType());
    }
}
