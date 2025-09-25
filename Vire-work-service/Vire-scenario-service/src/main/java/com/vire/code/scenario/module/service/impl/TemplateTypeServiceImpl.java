package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.form.TemplateTypeCreateRequest;
import com.vire.code.scenario.module.entity.form.TemplateTypeModifyRequest;
import com.vire.code.scenario.module.entity.model.TemplateType;
import com.vire.code.scenario.module.entity.vo.TemplateTypeVo;
import com.vire.code.scenario.module.mapper.TemplateTypeMapper;
import com.vire.code.scenario.module.service.ITemplateTypeService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


@Service
public class TemplateTypeServiceImpl extends ServiceImpl<TemplateTypeMapper, TemplateType>
        implements ITemplateTypeService {

    @Override
    public List<TemplateTypeVo> getList(String keyword) {
        LambdaQueryWrapper<TemplateType> query = Wrappers.lambdaQuery();
        if (StringUtils.isNotBlank(keyword)) {
            query = query.like(TemplateType::getName, keyword).or()
                    .like(TemplateType::getDisplayName, keyword);
        }
        List<TemplateTypeVo> templateTypes = baseMapper.selectList(query).stream().map(e -> {
            TemplateTypeVo vo = new TemplateTypeVo();
            BeanUtils.copyProperties(e, vo);
            return vo;
        }).collect(Collectors.toList());
        return templateTypes;
    }

    @Override
    public TemplateTypeVo get(long id) {
        TemplateType templateType = baseMapper.selectById(id);
        TemplateTypeVo templateTypeVo = new TemplateTypeVo();
        BeanUtils.copyProperties(templateType, templateTypeVo);
        return templateTypeVo;
    }

    @Override
    public long create(TemplateTypeCreateRequest request) {
        TemplateType templateType = new TemplateType();
        BeanUtils.copyProperties(request, templateType);
        baseMapper.insert(templateType);
        return templateType.getId();
    }

    @Override
    public void modify(long id, TemplateTypeModifyRequest request) {
        TemplateType templateType = baseMapper.selectById(id);
        if (templateType == null) {
            throw new ServiceException("模板类型不存在");
        }

        TemplateType newTemplateType = new TemplateType();
        BeanUtils.copyProperties(request, newTemplateType);
        newTemplateType.setId(id);

        baseMapper.updateById(newTemplateType);
    }

    @Override
    public void remove(long id) {
        baseMapper.deleteById(id);
    }

}




