package com.vire.code.scenario.experiment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.experiment.entity.form.ExpFactorCreateRequest;
import com.vire.code.scenario.experiment.entity.form.ExpFactorModifyRequest;
import com.vire.code.scenario.experiment.entity.model.ExpFactor;
import com.vire.code.scenario.experiment.entity.vo.ExpFactorVo;
import com.vire.code.scenario.experiment.entity.vo.ExpParamVo;
import com.vire.code.scenario.experiment.mapper.ExpParamMapper;
import com.vire.code.scenario.experiment.service.IExpFactorService;
import com.vire.code.scenario.experiment.mapper.ExpFactorMapper;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service
public class ExpFactorServiceImpl extends ServiceImpl<ExpFactorMapper, ExpFactor>
        implements IExpFactorService {

    @Autowired
    private ExpParamMapper paramMapper;

    @Override
    public List<ExpFactorVo> getFactors(long schemeId) {
        LambdaQueryWrapper<ExpFactor> query = Wrappers.<ExpFactor>lambdaQuery().eq(ExpFactor::getSchemeId, schemeId);
        List<ExpFactor> factors = baseMapper.selectList(query);

        List<Long> paramIds = factors.stream().map(ExpFactor::getParamId).collect(Collectors.toList());
        Map<Long, ExpParamVo> paramMap = getParamMap(paramIds);

        List<ExpFactorVo> factorVoList = new ArrayList<>();
        for (ExpFactor factor : factors) {
            ExpFactorVo factorVo = new ExpFactorVo();
            BeanUtils.copyProperties(factor, factorVo);
            factorVo.setParam(paramMap.get(factor.getParamId()));
            factorVoList.add(factorVo);
        }

        return factorVoList;
    }

    private Map<Long, ExpParamVo> getParamMap(List<Long> paramIds) {
        if (CollectionUtils.isEmpty(paramIds)) {
            return Collections.emptyMap();
        }
        return paramMapper.selectBatchIds(paramIds).stream().map(p -> {
            ExpParamVo paramVo = new ExpParamVo();
            BeanUtils.copyProperties(p, paramVo);
            return paramVo;
        }).collect(Collectors.toMap(ExpParamVo::getId, p -> p));
    }

    @Override
    public long create(ExpFactorCreateRequest request) {
        ExpFactor factor = new ExpFactor();
        BeanUtils.copyProperties(request, factor);
        baseMapper.insert(factor);
        return factor.getId();
    }

    @Override
    public void modify(long id, ExpFactorModifyRequest request) {
        ExpFactor factor = baseMapper.selectById(id);
        if (factor == null) {
            throw new ServiceException("因子不存在");
        }
        BeanUtils.copyProperties(request, factor);
        factor.setId(id);
        baseMapper.updateById(factor);
    }

    @Override
    public void remove(long id) {
        baseMapper.deleteById(id);
    }

}




