package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.form.ModelCreateRequest;
import com.vire.code.scenario.module.entity.form.ModelModifyRequest;
import com.vire.code.scenario.module.entity.model.Model;
import com.vire.code.scenario.module.entity.model.ModelParam;
import com.vire.code.scenario.module.entity.model.PlatParam;
import com.vire.code.scenario.module.entity.vo.ModelVo;
import com.vire.code.scenario.module.mapper.ModelParamMapper;
import com.vire.code.scenario.module.service.IModelService;
import com.vire.code.scenario.module.mapper.ModelMapper;
import com.vire.code.scenario.module.utils.ScriptUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ModelServiceImpl extends ServiceImpl<ModelMapper, Model>
        implements IModelService {

    @Autowired
    private ModelParamMapper modelParamMapper;

    @Override
    public List<ModelVo> getList(Long modelTypeId, String keyword) {
        LambdaQueryWrapper<Model> query = Wrappers.lambdaQuery();
        if (modelTypeId != null) {
            query = query.eq(Model::getTypeId, modelTypeId);
        }
        if (StringUtils.isNotBlank(keyword)) {
            query = query.like(Model::getName, keyword);
        }

        List<ModelVo> models = baseMapper.selectList(query).stream().map(e -> {
            ModelVo vo = new ModelVo();
            BeanUtils.copyProperties(e, vo);
            return vo;
        }).collect(Collectors.toList());
        return models;
    }

    @Override
    public ModelVo get(Long id) {
        Model model = baseMapper.selectById(id);
        ModelVo modelVo = new ModelVo();
        BeanUtils.copyProperties(model, modelVo);
        return modelVo;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public long create(ModelCreateRequest request) {
        Model model = new Model();
        BeanUtils.copyProperties(request, model);
        baseMapper.insert(model);
        createParams(request.getTemplate(), model.getId());
        return model.getId();
    }

    private void createParams(String template, long modelId) {
        if (StringUtils.isBlank(template)) {
            return;
        }

        List<ModelParam> params = modelParamMapper.selectList(Wrappers.<ModelParam>lambdaQuery()
                .select(ModelParam::getName)
                .eq(ModelParam::getModelId, modelId)
        );

        Map<String, Boolean> paramMap = new HashMap<>();
        for (ModelParam param : params) {
            paramMap.put(param.getName(), true);
        }

        ScriptUtil.extractParams(template).stream().map(name -> {
            if (!paramMap.containsKey(name)) {
                ModelParam p = new ModelParam();
                p.setName(name);
                p.setModelId(modelId);
                return p;
            }
            return null;
        }).filter(Objects::nonNull).forEach(p -> modelParamMapper.insert(p));
    }

    @Override
    public void modify(Long id, ModelModifyRequest request) {
        Model model = baseMapper.selectById(id);
        if (model == null) {
            throw new ServiceException("模型不存在");
        }

        Model newModel = new Model();
        BeanUtils.copyProperties(request, newModel);
        newModel.setId(id);

        baseMapper.updateById(newModel);

        createParams(request.getTemplate(), model.getId());
    }

    @Override
    public void remove(Long id) {
        baseMapper.deleteById(id);
    }

}




