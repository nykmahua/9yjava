package com.vire.code.scenario.experiment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.experiment.entity.form.ExpSchemeCreateRequest;
import com.vire.code.scenario.experiment.entity.form.ExpSchemeModifyRequest;
import com.vire.code.scenario.experiment.entity.model.ExpScheme;
import com.vire.code.scenario.experiment.entity.vo.ExpSchemeVo;
import com.vire.code.scenario.experiment.service.IExpSchemeService;
import com.vire.code.scenario.experiment.mapper.ExpSchemeMapper;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


@Service
public class ExpSchemeServiceImpl extends ServiceImpl<ExpSchemeMapper, ExpScheme>
        implements IExpSchemeService {

    @Override
    public List<ExpSchemeVo> getSchemes(String keyword) {
        LambdaQueryWrapper<ExpScheme> query = Wrappers.lambdaQuery();
        if (StringUtils.isNotBlank(keyword)) {
            query.like(ExpScheme::getName, keyword);
        }

        List<ExpScheme> schemes = baseMapper.selectList(query);
        List<ExpSchemeVo> schemeVoList = new ArrayList<>();
        for (ExpScheme scheme : schemes) {
            ExpSchemeVo schemeVo = new ExpSchemeVo();
            BeanUtils.copyProperties(scheme, schemeVo);
            schemeVoList.add(schemeVo);
        }

        return schemeVoList;
    }

    @Override
    public long create(ExpSchemeCreateRequest request) {
        ExpScheme scheme = new ExpScheme();
        BeanUtils.copyProperties(request, scheme);
        baseMapper.insert(scheme);
        return scheme.getId();
    }

    @Override
    public void modify(long id, ExpSchemeModifyRequest request) {
        ExpScheme scheme = baseMapper.selectById(id);
        if (scheme == null) {
            throw new ServiceException("方案不存在");
        }
        BeanUtils.copyProperties(request, scheme);
        scheme.setId(id);
        baseMapper.updateById(scheme);
    }

    @Override
    public void remove(long id) {
        baseMapper.deleteById(id);
    }

}




