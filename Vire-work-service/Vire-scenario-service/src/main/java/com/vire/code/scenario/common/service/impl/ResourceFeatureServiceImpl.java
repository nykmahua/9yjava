package com.vire.code.scenario.common.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.common.entity.form.ResourceFeatureCreateRequest;
import com.vire.code.scenario.common.entity.form.ResourceFeatureModifyRequest;
import com.vire.code.scenario.common.entity.model.ResourceFeature;
import com.vire.code.scenario.common.entity.model.ResourceFeature;
import com.vire.code.scenario.common.entity.vo.ResourceFeatureVo;
import com.vire.code.scenario.common.service.IResourceFeatureService;
import com.vire.code.scenario.common.mapper.ResourceFeatureMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;


@Service
public class ResourceFeatureServiceImpl extends ServiceImpl<ResourceFeatureMapper, ResourceFeature>
        implements IResourceFeatureService {

    @Override
    public List<ResourceFeatureVo> getFeaturesByLayerId(long layerId) {
        LambdaQueryWrapper<ResourceFeature> query = Wrappers.<ResourceFeature>lambdaQuery().
                eq(ResourceFeature::getLayerId, layerId);

        List<ResourceFeatureVo> features = baseMapper.selectList(query).stream().map(m -> {
            ResourceFeatureVo vo = new ResourceFeatureVo();
            BeanUtils.copyProperties(m, vo);
            return vo;
        }).collect(Collectors.toList());

        return features;
    }

    @Override
    public long create(ResourceFeatureCreateRequest request) {
        ResourceFeature group = new ResourceFeature();
        BeanUtils.copyProperties(request, group);

        baseMapper.insert(group);

        return group.getId();
    }

    @Override
    public void modify(long id, ResourceFeatureModifyRequest request) {
        ResourceFeature group = new ResourceFeature();
        BeanUtils.copyProperties(request, group);
        group.setId(id);

        baseMapper.updateById(group);
    }

    @Override
    public void remove(long id) {
        baseMapper.deleteById(id);
    }


}




