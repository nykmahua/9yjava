package com.vire.code.scenario.common.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.common.entity.form.ResourceLayerGroupCreateRequest;
import com.vire.code.scenario.common.entity.form.ResourceLayerGroupModifyRequest;
import com.vire.code.scenario.common.entity.model.ResourceLayerGroup;
import com.vire.code.scenario.common.entity.vo.ResourceLayerTreeVo;

import java.util.List;


public interface IResourceLayerGroupService extends IService<ResourceLayerGroup> {

    List<ResourceLayerTreeVo> getTree(String keyword);

    long create(ResourceLayerGroupCreateRequest request);

    void modify(long id, ResourceLayerGroupModifyRequest request);

    void remove(long id);

}
