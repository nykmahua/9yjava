package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.model.*;
import com.vire.code.scenario.module.mapper.*;
import com.vire.code.scenario.module.service.IScriptGenerateService;
import com.vire.code.scenario.module.utils.ScriptUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ScriptGenerateService implements IScriptGenerateService {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ModelParamMapper modelParamMapper;

    @Autowired
    private PlatTypeMapper platTypeMapper;

    @Autowired
    private PlatParamMapper platParamMapper;

    @Autowired
    private PlatComponentMapper platComponentMapper;

    @Autowired
    private PlatComponentParamMapper platComponentParamMapper;

    @Override
    public String genComponentScript(long id) {
        Model model = getModel(id);
        Map<String, String> params = getModelParams(id);
        String template = model.getTemplate();
        return ScriptUtil.render(template, params);
    }

    @Override
    public String genPlatformTypeScript(long id) {
        PlatType platType = getPlatType(id);
        Map<String, String> params = getPlatParams(id);
        String template = platType.getTemplate();
        String script = ScriptUtil.render(template, params);

        String componentScript = genPlatformTypeComponentScript(id);
        script = StringUtils.replace(script, "$block_component$", componentScript);

        return script;
    }

    public String genPlatformTypeComponentScript(long platId) {
        StringBuilder builder = new StringBuilder();
        List<PlatComponent> platComponents = getPlatComponents(platId);

        for (PlatComponent platComponent : platComponents) {
            Map<String, String> params = getPlatComponentParams(platComponent.getId());
            Model model = getModel(platComponent.getComponentId());
            String template = model.getTemplate();
            String script = ScriptUtil.render(template, params);

            builder.append(script);
            builder.append("\n");
        }

        return builder.toString();
    }

    public Model getModel(long id) {
        Model model = modelMapper.selectById(id);
        if (model == null) {
            log.warn("组件模型 {} 不存在", id);
            throw new ServiceException("组件模型不存在");
        }
        return model;
    }

    public Map<String, String> getModelParams(long modelId) {
        List<ModelParam> params = modelParamMapper.selectList(Wrappers.
                <ModelParam>lambdaQuery().eq(ModelParam::getModelId, modelId));
        return ScriptUtil.toParamMap(params, ModelParam::getName, ModelParam::getValue, ModelParam::getUnit);
    }

    public PlatType getPlatType(long id) {
        PlatType platType = platTypeMapper.selectById(id);
        if (platType == null) {
            log.warn("平台类型 {} 不存在", id);
            throw new ServiceException("平台类型不存在");
        }
        return platType;
    }

    public Map<String, String> getPlatParams(long platId) {
        List<PlatParam> params = platParamMapper.selectList(Wrappers.
                <PlatParam>lambdaQuery().eq(PlatParam::getPlatTypeId, platId));
        return ScriptUtil.toParamMap(params, PlatParam::getName, PlatParam::getValue, PlatParam::getUnit);
    }

    public List<PlatComponent> getPlatComponents(long platId) {
        return platComponentMapper.selectList(Wrappers.<PlatComponent>lambdaQuery()
                .eq(PlatComponent::getPlatTypeId, platId));
    }

    public Map<String, String> getPlatComponentParams(long componentId) {
        List<PlatComponentParam> params = platComponentParamMapper.selectList(Wrappers.
                <PlatComponentParam>lambdaQuery().eq(PlatComponentParam::getComponentId, componentId));
        return ScriptUtil.toParamMap(params, PlatComponentParam::getName, PlatComponentParam::getValue, PlatComponentParam::getUnit);
    }

}
