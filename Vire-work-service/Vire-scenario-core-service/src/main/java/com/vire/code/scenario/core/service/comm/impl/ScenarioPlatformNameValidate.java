package com.vire.code.scenario.core.service.comm.impl;

import com.vire.code.scenario.core.enums.BusinessTypeEnum;
import com.vire.code.scenario.core.service.IScenarioPlatformService;
import com.vire.code.scenario.core.service.comm.BusinessNameExistValidate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class ScenarioPlatformNameValidate implements BusinessNameExistValidate {

    @Resource
    private IScenarioPlatformService scenarioPlatformService;

    @Override
    public BusinessTypeEnum businessType() {
        return BusinessTypeEnum.SCENARIO;
    }

    @Override
    public boolean exists(Long businessId,String businessName) {
        return scenarioPlatformService.externalValidateNameExist(businessId,businessName);
    }
}
