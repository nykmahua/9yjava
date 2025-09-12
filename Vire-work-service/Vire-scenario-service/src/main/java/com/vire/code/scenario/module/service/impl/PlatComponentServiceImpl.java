package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.form.PlatComponentCreateRequest;
import com.vire.code.scenario.module.entity.form.PlatComponentModifyRequest;
import com.vire.code.scenario.module.entity.model.Model;
import com.vire.code.scenario.module.entity.model.ModelParam;
import com.vire.code.scenario.module.entity.model.PlatComponent;
import com.vire.code.scenario.module.entity.model.PlatComponentParam;
import com.vire.code.scenario.module.entity.vo.PlatComponentVo;
import com.vire.code.scenario.module.mapper.ModelMapper;
import com.vire.code.scenario.module.mapper.ModelParamMapper;
import com.vire.code.scenario.module.mapper.PlatComponentParamMapper;
import com.vire.code.scenario.module.service.IPlatComponentService;
import com.vire.code.scenario.module.mapper.PlatComponentMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

        List<Long> componentIds = platComponents.stream().
                map(PlatComponentVo::getComponentId).
                distinct().
                collect(Collectors.toList());
        Map<Long, String> typeMap = getTypeMap(componentIds);
        platComponents.forEach(p -> p.setType(typeMap.get(p.getComponentId())));

        return platComponents;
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

    public Map<Long, String> getTypeMap(List<Long> componentIds) {
        if (componentIds == null || componentIds.isEmpty()) {
            return new HashMap<>();
        }
        return modelMapper.selectList(Wrappers.<Model>lambdaQuery()
                        .in(Model::getId, componentIds)
                        .select(Model::getId, Model::getType))
                .stream().collect(Collectors.toMap(Model::getId, Model::getType));
    }

    @Override
    public long create(PlatComponentCreateRequest request) {
        PlatComponent platComponent = new PlatComponent();
        BeanUtils.copyProperties(request, platComponent);
        baseMapper.insert(platComponent);
        copyParams(platComponent.getId(), platComponent.getComponentId());
        return platComponent.getId();
    }

    public void copyParams(long platformComponentId, long componentId) {
        List<ModelParam> params = modelParamMapper.selectList(Wrappers.<ModelParam>lambdaQuery().eq(ModelParam::getModelId, componentId));
        List<PlatComponentParam> copiedParams = params.stream().map(p -> {
            PlatComponentParam cp = new PlatComponentParam();
            BeanUtils.copyProperties(p, cp);
            cp.setComponentId(platformComponentId);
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




