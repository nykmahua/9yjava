package com.vire.code.behavior.service.v2.impl;

import com.vire.code.behavior.entity.model.v2.BehaviorLibrary;
import com.vire.code.behavior.service.v2.IGenerateBehaviorScriptService;
import com.vire.code.behavior.utils.BehaviorScriptUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class GenerateBehaviorScriptServiceImpl implements IGenerateBehaviorScriptService {

    @Resource
    private BehaviorScriptUtils behaviorScriptUtils;

    @Override
    public String previewScript(Long behaviorId) {
        return behaviorScriptUtils.previewScript(behaviorId);
    }
}
