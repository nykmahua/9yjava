package com.vire.code.scenario.common.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.common.entity.form.ResourceLayerCreateRequest;
import com.vire.code.scenario.common.entity.form.ResourceLayerModifyRequest;
import com.vire.code.scenario.common.entity.model.ResourceLayer;
import com.vire.code.scenario.common.entity.vo.ResourceLayerVo;
import com.vire.code.scenario.common.mapper.ResourceLayerMapper;
import com.vire.code.scenario.common.service.IResourceLayerService;
import com.vire.code.scenario.common.utils.IdUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
public class ResourceLayerServiceImpl extends ServiceImpl<ResourceLayerMapper, ResourceLayer>
        implements IResourceLayerService {

    @Override
    public ResourceLayerVo get(long id) {
        ResourceLayer layer = this.getById(id);
        ResourceLayerVo resourceLayerVo = new ResourceLayerVo();
        BeanUtils.copyProperties(layer, resourceLayerVo);
        return resourceLayerVo;
    }

    @Override
    public long create(ResourceLayerCreateRequest request) {
        ResourceLayer layer = new ResourceLayer();
        BeanUtils.copyProperties(request, layer);
        layer.setUuid(IdUtil.uuid());
        layer.setVisible(true);

        baseMapper.insert(layer);

        return layer.getId();
    }

    @Override
    public void modify(long id, ResourceLayerModifyRequest request) {
        ResourceLayer originLayer = baseMapper.selectById(id);
        if (originLayer == null) {
            throw new ServiceException("图层不存在");
        }

        ResourceLayer layer = new ResourceLayer();
        BeanUtils.copyProperties(request, layer);
        layer.setId(id);

        baseMapper.updateById(layer);
    }

    @Override
    public void remove(long id) {
        // TODO: 检测有无子数据
        baseMapper.deleteById(id);
    }

}




