package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.common.utils.IdUtil;
import com.vire.code.scenario.module.entity.form.PlatComponentCreateRequest;
import com.vire.code.scenario.module.entity.form.PlatComponentModifyRequest;
import com.vire.code.scenario.module.entity.model.*;
import com.vire.code.scenario.module.entity.vo.PlatComponentParamVo;
import com.vire.code.scenario.module.entity.vo.PlatComponentVo;
import com.vire.code.scenario.module.mapper.*;
import com.vire.code.scenario.module.service.IPlatComponentService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PlatComponentServiceImpl extends ServiceImpl<PlatComponentMapper, PlatComponent>
        implements IPlatComponentService {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ModelParamMapper modelParamMapper;

    @Autowired
    private PlatComponentParamMapper platComponentParamMapper;

    @Autowired
    private PlatTypeMapper platTypeMapper;

    @Override
    public List<PlatComponentVo> getList(Long platTypeId, String keyword) {
        LambdaQueryWrapper<PlatComponent> query = Wrappers.<PlatComponent>lambdaQuery().eq(PlatComponent::getPlatTypeId, platTypeId);
        if (StringUtils.isNotBlank(keyword)) {
            query = query.like(PlatComponent::getName, keyword);
        }

        List<PlatComponentVo> platComponents = baseMapper.selectList(query).stream().map(e -> {
            PlatComponentVo vo = new PlatComponentVo();
            BeanUtils.copyProperties(e, vo);
            return vo;
        }).collect(Collectors.toList());

        List<Long> componentIds = new ArrayList<>();
        List<Long> platComponentIds = new ArrayList<>();
        for (PlatComponentVo platComponent : platComponents) {
            platComponentIds.add(platComponent.getId());
            componentIds.add(platComponent.getComponentId());
        }

        Map<Long, Model> parentCmpMap = getParentCmpMap(componentIds);
        Map<Long, List<PlatComponentParamVo>> paramsMap = getParamsMap(platComponentIds);

        for (PlatComponentVo p : platComponents) {
            if (parentCmpMap != null) {
                Model parentCmp = parentCmpMap.get(p.getComponentId());
                if (parentCmp != null) {
                    p.setCmpCategoryId(parentCmp.getTypeId());
                    p.setType(parentCmp.getType());
                    p.setParentName(parentCmp.getName());
                }
            }
            p.setParams(paramsMap.get(p.getId()));
        }

        return platComponents;
    }

    private Map<Long, List<PlatComponentParamVo>> getParamsMap(List<Long> componentIds) {
        if (componentIds == null || componentIds.isEmpty()) {
            return new HashMap<>();
        }

        LambdaQueryWrapper<PlatComponentParam> query = Wrappers.<PlatComponentParam>lambdaQuery().
                in(PlatComponentParam::getComponentId, componentIds);

        List<PlatComponentParamVo> params = platComponentParamMapper.selectList(query)
                .stream().map(e -> {
                    PlatComponentParamVo vo = new PlatComponentParamVo();
                    BeanUtils.copyProperties(e, vo);
                    return vo;
                }).collect(Collectors.toList());

        Map<Long, List<PlatComponentParamVo>> paramMap = new HashMap<>();
        for (PlatComponentParamVo param : params) {
            Long componentId = param.getComponentId();
            List<PlatComponentParamVo> cParams = paramMap.getOrDefault(componentId, new ArrayList<>());
            cParams.add(param);
            paramMap.put(componentId, cParams);
        }

        return paramMap;
    }

    @Override
    public PlatComponentVo get(Long id) {
        PlatComponent platComponent = baseMapper.selectById(id);
        PlatComponentVo platComponentVo = new PlatComponentVo();
        BeanUtils.copyProperties(platComponent, platComponentVo);

        Model model = modelMapper.selectById(platComponent.getComponentId());
        if (model == null) {
            log.warn("组件模型 {} 不存在", platComponent.getComponentId());
            throw new ServiceException("组件模型不存在");
        }

        platComponentVo.setType(model.getType());

        return platComponentVo;
    }

    private Map<Long, Model> getParentCmpMap(List<Long> componentIds) {
        if (componentIds == null || componentIds.isEmpty()) {
            return null;
        }
        List<Model> models = modelMapper.selectList(Wrappers.<Model>lambdaQuery()
                .in(Model::getId, componentIds)
                .select(Model::getId, Model::getType, Model::getTypeId, Model::getName));
        Map<Long, Model> parentCmpMap = new HashMap<>();
        for (Model model : models) {
            parentCmpMap.put(model.getId(), model);
        }
        return parentCmpMap;
    }

    @Override
    public long create(PlatComponentCreateRequest request) {
        Long platTypeId = request.getPlatTypeId();
        Long componentId = request.getComponentId();
        PlatType platType = platTypeMapper.selectById(platTypeId);
        if (platType == null) {
            throw new ServiceException("平台类型不存在");
        }
        Model component = modelMapper.selectById(componentId);
        if (component == null) {
            throw new ServiceException("组件不存在");
        }

        PlatComponent platComponent = new PlatComponent();
        BeanUtils.copyProperties(request, platComponent);
        platComponent.setUuid(IdUtil.uuid());
        platComponent.setPlatTypeUuid(platType.getUuid());
        platComponent.setComponentUuid(component.getUuid());
        baseMapper.insert(platComponent);
        copyParams(platComponent.getId(), platComponent.getUuid(), platComponent.getComponentId());
        return platComponent.getId();
    }

    public void copyParams(long platformComponentId, String platComponentUuid, long componentId) {
        List<ModelParam> params = modelParamMapper.selectList(Wrappers.<ModelParam>lambdaQuery().eq(ModelParam::getModelId, componentId));
        List<PlatComponentParam> copiedParams = params.stream().map(p -> {
            PlatComponentParam cp = new PlatComponentParam();
            BeanUtils.copyProperties(p, cp);
            cp.setComponentId(platformComponentId);
            cp.setComponentUuid(platComponentUuid);
            return cp;
        }).collect(Collectors.toList());
        for (PlatComponentParam copiedParam : copiedParams) {
            platComponentParamMapper.insert(copiedParam);
        }
    }

    @Override
    public void modify(Long id, PlatComponentModifyRequest request) {
        PlatComponent platComponent = baseMapper.selectById(id);
        if (platComponent == null) {
            throw new ServiceException("平台类型组件不存在");
        }

        PlatComponent newPlatComponent = new PlatComponent();
        BeanUtils.copyProperties(request, newPlatComponent);
        newPlatComponent.setId(id);

        baseMapper.updateById(newPlatComponent);
    }

    @Override
    public void remove(Long id) {
        baseMapper.deleteById(id);
    }

}




