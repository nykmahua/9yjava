package com.vire.code.scenario.common.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.common.entity.form.ResourceLayerCreateRequest;
import com.vire.code.scenario.common.entity.form.ResourceLayerModifyRequest;
import com.vire.code.scenario.common.entity.model.ResourceLayer;
import com.vire.code.scenario.common.entity.vo.ResourceLayerVo;


public interface IResourceLayerService extends IService<ResourceLayer> {

    ResourceLayerVo get(long id);

    long create(ResourceLayerCreateRequest request);

    void modify(long id, ResourceLayerModifyRequest request);

    void remove(long id);

}
