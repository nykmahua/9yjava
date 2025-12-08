package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.common.utils.TreeBuilder;
import com.vire.code.scenario.module.entity.form.TemplateParamCreateRequest;
import com.vire.code.scenario.module.entity.form.TemplateParamModifyRequest;
import com.vire.code.scenario.module.entity.model.TemplateParam;
import com.vire.code.scenario.module.entity.model.TemplateType;
import com.vire.code.scenario.module.entity.model.UnitType;
import com.vire.code.scenario.module.entity.model.json.Unit;
import com.vire.code.scenario.module.entity.vo.TemplateParamVo;
import com.vire.code.scenario.module.mapper.TemplateParamMapper;
import com.vire.code.scenario.module.mapper.TemplateTypeMapper;
import com.vire.code.scenario.module.mapper.UnitTypeMapper;
import com.vire.code.scenario.module.service.ITemplateParamService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service
public class TemplateParamServiceImpl extends ServiceImpl<TemplateParamMapper, TemplateParam>
        implements ITemplateParamService {

    @Autowired
    private TemplateTypeMapper templateTypeMapper;

    @Autowired
    private UnitTypeMapper unitTypeMapper;

    @Override
    public List<TemplateParamVo> getList(Long typeId, String typeName) {
        LambdaQueryWrapper<TemplateParam> query = Wrappers.lambdaQuery();

        if (typeId != null) {
            query.eq(TemplateParam::getTypeId, typeId);
        } else if (typeName != null) {
            TemplateType templateType = templateTypeMapper.selectOne(Wrappers.<TemplateType>lambdaQuery()
                    .eq(TemplateType::getName, typeName));
            if (templateType == null) {
                return Collections.emptyList();
            }
            query.eq(TemplateParam::getTypeId, templateType.getId());
        }

        List<TemplateParam> params = baseMapper.selectList(query);

        List<Long> unitTypeIds = params.stream().map(TemplateParam::getUnitTypeId).collect(Collectors.toList());
        Map<Long, List<String>> candidateUnitsMap = getCandidateUnitsMap(unitTypeIds);

        List<TemplateParamVo> templateParams = params.stream().map(e -> {
            TemplateParamVo vo = new TemplateParamVo();
            BeanUtils.copyProperties(e, vo);
            vo.setCandidateUnits(candidateUnitsMap.get(e.getUnitTypeId()));
            return vo;
        }).collect(Collectors.toList());

        List<TemplateParamVo> tree = TreeBuilder.build(templateParams);

        return tree;
    }

    @Override
    public Map<String, TemplateParamVo> getMap(String typeName) {
        List<TemplateParamVo> templateParams = getList(null, typeName);
        if (templateParams == null || templateParams.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, TemplateParamVo> paramMap = new HashMap<>();
        for (TemplateParamVo param : templateParams) {
            paramMap.put(param.getName(), param);
        }

        return paramMap;
    }

    private Map<Long, List<String>> getCandidateUnitsMap(List<Long> unitTypeIds) {
        if (unitTypeIds == null || unitTypeIds.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<Long, List<String>> candidateUnitsMap = new HashMap<>();

        LambdaQueryWrapper<UnitType> query = Wrappers.lambdaQuery();
        query.in(UnitType::getId, unitTypeIds);

        List<UnitType> unitTypes = unitTypeMapper.selectList(query);
        for (UnitType unitType : unitTypes) {
            List<Unit> units = unitType.getUnits();
            if (units == null) {
                continue;
            }
            List<String> candidateUnits = units.stream().map(Unit::getName).collect(Collectors.toList());
            candidateUnitsMap.put(unitType.getId(), candidateUnits);
        }

        return candidateUnitsMap;
    }

    @Override
    public TemplateParamVo get(long id) {
        TemplateParam templateParam = baseMapper.selectById(id);
        TemplateParamVo templateParamVo = new TemplateParamVo();
        BeanUtils.copyProperties(templateParam, templateParamVo);
        return templateParamVo;
    }

    @Override
    public long create(TemplateParamCreateRequest request) {
        TemplateParam templateParam = new TemplateParam();
        BeanUtils.copyProperties(request, templateParam);
        baseMapper.insert(templateParam);
        return templateParam.getId();
    }

    @Override
    public void modify(long id, TemplateParamModifyRequest request) {
        TemplateParam templateParam = baseMapper.selectById(id);
        if (templateParam == null) {
            throw new ServiceException("模板参数不存在");
        }

        TemplateParam newTemplateParam = new TemplateParam();
        BeanUtils.copyProperties(request, newTemplateParam);
        newTemplateParam.setId(id);

        baseMapper.updateById(newTemplateParam);
    }

    @Override
    public void remove(long id) {
        baseMapper.deleteById(id);
    }


}




