package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.form.ModelParamCreateRequest;
import com.vire.code.scenario.module.entity.form.ModelParamModifyRequest;
import com.vire.code.scenario.module.entity.model.ModelParam;
import com.vire.code.scenario.module.entity.vo.ModelParamVo;
import com.vire.code.scenario.module.service.IModelParamService;
import com.vire.code.scenario.module.mapper.ModelParamMapper;
import com.vire.code.scenario.scenario.utils.CollUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ModelParamServiceImpl extends ServiceImpl<ModelParamMapper, ModelParam>
        implements IModelParamService {

    @Override
    public List<ModelParamVo> getList(Long modelId, String keyword) {
        LambdaQueryWrapper<ModelParam> query = Wrappers.<ModelParam>lambdaQuery().eq(ModelParam::getModelId, modelId);
        if (StringUtils.isNotBlank(keyword)) {
            query = query.like(ModelParam::getName, keyword);
        }

        List<ModelParamVo> modelParams = baseMapper.selectList(query).stream().map(e -> {
            ModelParamVo vo = new ModelParamVo();
            BeanUtils.copyProperties(e, vo);
            return vo;
        }).collect(Collectors.toList());
        return modelParams;
    }

    @Override
    public ModelParamVo get(Long id) {
        ModelParam modelParam = baseMapper.selectById(id);
        ModelParamVo modelParamVo = new ModelParamVo();
        BeanUtils.copyProperties(modelParam, modelParamVo);
        return modelParamVo;
    }

    @Override
    public long create(ModelParamCreateRequest request) {
        ModelParam modelParam = new ModelParam();
        BeanUtils.copyProperties(request, modelParam);
        baseMapper.insert(modelParam);
        return modelParam.getId();
    }

    @Override
    public void modify(Long id, ModelParamModifyRequest request) {
        ModelParam modelParam = baseMapper.selectById(id);
        if (modelParam == null) {
            throw new ServiceException("模型参数不存在");
        }

        ModelParam newModelParam = new ModelParam();
        BeanUtils.copyProperties(request, newModelParam);
        newModelParam.setId(id);

        baseMapper.updateById(newModelParam);
    }

    @Override
    public void remove(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public Map<Long, List<ModelParam>> selectMapByModelId(List<Long> modelIdList) {
        if (CollUtils.isEmpty(modelIdList)) {
            return Collections.emptyMap();
        }
        LambdaQueryWrapper<ModelParam> queryWrapper = Wrappers.lambdaQuery(ModelParam.class)
                .in(ModelParam::getModelId, modelIdList);
        List<ModelParam> modelParamList = list(queryWrapper);
        return CollUtils.groupBy(modelParamList,ModelParam::getModelId);
    }
}




