package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.common.utils.TreeBuilder;
import com.vire.code.scenario.module.entity.form.TemplateParamCreateRequest;
import com.vire.code.scenario.module.entity.form.TemplateParamModifyRequest;
import com.vire.code.scenario.module.entity.model.TemplateParam;
import com.vire.code.scenario.module.entity.vo.TemplateParamVo;
import com.vire.code.scenario.module.mapper.TemplateParamMapper;
import com.vire.code.scenario.module.service.ITemplateParamService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


@Service
public class TemplateParamServiceImpl extends ServiceImpl<TemplateParamMapper, TemplateParam>
        implements ITemplateParamService {

    @Override
    public List<TemplateParamVo> getList(long typeId) {
        LambdaQueryWrapper<TemplateParam> query = Wrappers.<TemplateParam>lambdaQuery()
                .eq(TemplateParam::getTypeId, typeId);
        List<TemplateParamVo> templateParams = baseMapper.selectList(query).stream().map(e -> {
            TemplateParamVo vo = new TemplateParamVo();
            BeanUtils.copyProperties(e, vo);
            return vo;
        }).collect(Collectors.toList());

        List<TemplateParamVo> tree = TreeBuilder.build(templateParams);

        return tree;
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




