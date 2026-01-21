package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.model.*;
import com.vire.code.scenario.module.entity.vo.PlatTypeVo;
import com.vire.code.scenario.module.mapper.*;
import com.vire.code.scenario.module.service.IModelService;
import com.vire.code.scenario.module.service.IPlatComponentInternalLinkService;
import com.vire.code.scenario.module.service.IScriptGenerateService;
import com.vire.code.scenario.module.utils.script.*;
import com.vire.code.scenario.scenario.utils.CollUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.OutputStream;
import java.util.*;

@Slf4j
@Service
public class ScriptGenerateService implements IScriptGenerateService {

    @Value("${ewx.bin-path:}")
    private String ewxBinPath;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private IModelService modelService;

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

    @Autowired
    private IPlatComponentInternalLinkService platComponentInternalLinkService;

    @Override
    public String genComponentScript(long id) {
        Component component = getComponent(id);
        ScriptGenerator g = new ScriptGenerator();
        g.component(component);
        Optional<WsfScript> mainOpt = g.getMain();
        if (mainOpt.isPresent()) {
            return mainOpt.get().getContent();
        }
        return "";
    }

    @Override
    public String genComponentArchive(long id, OutputStream output) {
        Component component = getComponent(id);
        ScriptGenerator g = new ScriptGenerator();
        g.component(component);
        try {
            return g.archive(output);
        } catch (IOException e) {
            throw new ServiceException("脚本压缩失败");
        }
    }

    @Override
    public String genPlatformTypeScript(long id) {
        PlatformType platformType = getPlatType(id);
        ScriptGenerator g = new ScriptGenerator();
        g.platformType(platformType);
        Optional<WsfScript> mainOpt = g.getMain();
        if (mainOpt.isPresent()) {
            return mainOpt.get().getContent();
        }
        return "";
    }

    @Override
    public List<ScriptTreeNode> genPlatformTypeScriptTree(long id) {
        PlatformType platformType = getPlatType(id);
        ScriptGenerator g = new ScriptGenerator();
        g.platformType(platformType);
        return g.tree();
    }

    @Override
    public String genPlatformTypeArchive(long id, OutputStream output) {
        PlatformType platformType = getPlatType(id);
        ScriptGenerator g = new ScriptGenerator();
        g.platformType(platformType);
        try {
            return g.archive(output);
        } catch (IOException e) {
            throw new ServiceException("脚本压缩失败");
        }
    }

    @Override
    public String validatePlatformType(long id) {
        PlatformType platformType = getPlatType(id);
        ScriptGenerator g = new ScriptGenerator();
        g.setEwxBinPath(ewxBinPath);
        g.platformType(platformType);
        return g.validate();
    }

    @Override
    public String validateComponent(long id) {
        Component component = getComponent(id);
        ScriptGenerator g = new ScriptGenerator();
        g.setEwxBinPath(ewxBinPath);
        g.component(component);
        return g.validate();
    }

    public Component getComponent(Long id) {
        if (id == null) {
            return null;
        }

        Model model = modelMapper.selectById(id);
        if (model == null) {
            log.warn("组件模型 {} 不存在", id);
            throw new ServiceException("组件模型不存在");
        }

        Component component = new Component();
        component.setName(model.getName());
        component.setParent(model.getType());
        component.setParentType(null);
        component.setTemplate(model.getTemplate());
        component.setParams(getModelParams(id));

        return component;
    }

    public Map<String, String> getModelParams(long modelId) {
        List<ModelParam> params = modelParamMapper.selectList(Wrappers.
                <ModelParam>lambdaQuery().eq(ModelParam::getModelId, modelId));
        return ScriptUtil.toParamMap(params, ModelParam::getName, ModelParam::getValue, ModelParam::getDefaultValue, ModelParam::getUnit);
    }

    @Override
    public PlatformType getPlatType(long id) {
        PlatType platType = platTypeMapper.selectById(id);
        if (platType == null) {
            log.warn("平台类型 {} 不存在", id);
            throw new ServiceException("平台类型不存在");
        }

        String parent;
        Long parentId = platType.getParentId();
        PlatformType parentType = null;
        if (parentId != null) {
            parentType = getPlatType(parentId);
            parent = parentType.getName();
        } else {
            parent = "WSF_PLATFORM";
        }

        PlatformType platformType = new PlatformType();
        platformType.setName(platType.getName());
        platformType.setParent(parent);
        platformType.setParentType(parentType);
        platformType.setTemplate(platType.getTemplate());
        platformType.setParams(getPlatParams(id));
        platformType.setComponents(getPlatComponents(id));

        return platformType;
    }

    public Map<String, String> getPlatParams(long platId) {
        List<PlatParam> params = platParamMapper.selectList(Wrappers.
                <PlatParam>lambdaQuery().eq(PlatParam::getPlatTypeId, platId));
        return ScriptUtil.toParamMap(params, PlatParam::getName, PlatParam::getValue, PlatParam::getDefaultValue, PlatParam::getUnit);
    }

    public List<PlatformTypeComponent> getPlatComponents(long platId) {
        List<PlatComponent> platComponents = platComponentMapper.selectList(Wrappers.<PlatComponent>lambdaQuery()
                .eq(PlatComponent::getPlatTypeId, platId));

        if (CollUtils.isEmpty(platComponents)) {
            return Collections.emptyList();
        }
        List<Long> componentIdList = CollUtils.mapToList(platComponents, PlatComponent::getComponentId);
        // 查询
        Map<Long,List<String>> platComponentInternalLinkMap = platComponentInternalLinkService.selectMapByPlatTypeIdAndComponentId(platId,componentIdList);


        List<PlatformTypeComponent> rComponents = new ArrayList<>();
        for (PlatComponent platComponent : platComponents) {
            Component component = getComponent(platComponent.getComponentId());
            if (component == null) {
                continue;
            }

            PlatformTypeComponent rComponent = new PlatformTypeComponent();
            rComponent.setName(platComponent.getName());
            rComponent.setParent(component.getName());
            rComponent.setParentType(component);
            rComponent.setTemplate(component.getTemplate());
            rComponent.setParams(getPlatComponentParams(platComponent.getId()));
            if (platComponentInternalLinkMap.containsKey(platComponent.getComponentId())) {
                List<String> platformComponentNameList = platComponentInternalLinkMap.get(platComponent.getComponentId());
                rComponent.setInternalLinkComponentName(platformComponentNameList);
            }
            rComponents.add(rComponent);
        }

        return rComponents;
    }

    public Map<String, String> getPlatComponentParams(long componentId) {
        List<PlatComponentParam> params = platComponentParamMapper.selectList(Wrappers
                        .<PlatComponentParam>lambdaQuery()
                        .eq(PlatComponentParam::getComponentId, componentId)
                        .eq(PlatComponentParam::getIsEdit, CommonConstants.TRUE.toString()));
        return ScriptUtil.toParamMap(params, PlatComponentParam::getName, PlatComponentParam::getValue, PlatComponentParam::getDefaultValue, PlatComponentParam::getUnit);
    }

}
