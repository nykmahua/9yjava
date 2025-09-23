package com.vire.code.scenario.common.service;

import com.vire.code.scenario.common.entity.form.ResourceFeatureCreateRequest;
import com.vire.code.scenario.common.entity.form.ResourceFeatureModifyRequest;
import com.vire.code.scenario.common.entity.model.ResourceFeature;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.common.entity.vo.ResourceFeatureVo;

import java.util.List;


public interface IResourceFeatureService extends IService<ResourceFeature> {

    List<ResourceFeatureVo> getFeaturesByLayerId(long layerId);

    long create(ResourceFeatureCreateRequest request);

    void modify(long id, ResourceFeatureModifyRequest request);

    void remove(long id);

}
