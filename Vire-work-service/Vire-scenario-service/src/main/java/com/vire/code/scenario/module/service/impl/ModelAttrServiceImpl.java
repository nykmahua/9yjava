package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.module.entity.convert.IModelAttrConvert;
import com.vire.code.scenario.module.entity.model.ModelAttr;
import com.vire.code.scenario.module.entity.vo.ModelAttrVo;
import com.vire.code.scenario.module.mapper.IModelAttrMapper;
import com.vire.code.scenario.module.service.IModelAttrService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ModelAttrServiceImpl extends ServiceImpl<IModelAttrMapper, ModelAttr> implements IModelAttrService {

    @Resource
    private IModelAttrConvert modelAttrConvert;

    @Override
    public List<ModelAttrVo> listAll() {
        List<ModelAttr> attrs = baseMapper.selectList(Wrappers.lambdaQuery());
        return attrs.stream().map(modelAttrConvert::toVo).collect(Collectors.toList());
    }

}
