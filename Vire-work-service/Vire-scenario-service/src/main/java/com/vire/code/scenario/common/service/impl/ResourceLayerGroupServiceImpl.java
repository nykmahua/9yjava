package com.vire.code.scenario.common.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.common.entity.form.ResourceLayerGroupCreateRequest;
import com.vire.code.scenario.common.entity.form.ResourceLayerGroupModifyRequest;
import com.vire.code.scenario.common.entity.model.ResourceLayer;
import com.vire.code.scenario.common.entity.model.ResourceLayerGroup;
import com.vire.code.scenario.common.entity.vo.ResourceLayerTreeVo;
import com.vire.code.scenario.common.mapper.ResourceLayerGroupMapper;
import com.vire.code.scenario.common.mapper.ResourceLayerMapper;
import com.vire.code.scenario.common.service.IResourceLayerGroupService;
import com.vire.code.scenario.common.utils.IdUtil;
import com.vire.code.scenario.common.utils.TreeBuilder;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ResourceLayerGroupServiceImpl extends ServiceImpl<ResourceLayerGroupMapper, ResourceLayerGroup>
        implements IResourceLayerGroupService {

    @Autowired
    private ResourceLayerMapper resourceLayerMapper;

    @Override
    public List<ResourceLayerTreeVo> getTree(String keyword) {
        LambdaQueryWrapper<ResourceLayerGroup> query = new LambdaQueryWrapper<>();
        List<ResourceLayerGroup> eGroups = baseMapper.selectList(query);

        List<ResourceLayerTreeVo> groups = eGroups.stream().map(g -> {
            ResourceLayerTreeVo vo = new ResourceLayerTreeVo();
            BeanUtils.copyProperties(g, vo);

            vo.setNodeType(ResourceLayerTreeVo.NodeType.GROUP);
            return vo;
        }).collect(Collectors.toList());

        Set<Long> groupIds = groups.stream().map(ResourceLayerTreeVo::getId).collect(Collectors.toSet());
        Map<Long, List<ResourceLayerTreeVo>> layers = getLayers(groupIds);
        groups.forEach(g -> g.setChildren(layers.get(g.getId())));

        groups = TreeBuilder.build(groups);

        return groups;
    }

    private Map<Long, List<ResourceLayerTreeVo>> getLayers(Set<Long> groupIds) {
        if (groupIds == null || groupIds.isEmpty()) {
            return Collections.emptyMap();
        }

        LambdaQueryWrapper<ResourceLayer> query = Wrappers.<ResourceLayer>lambdaQuery()
                .in(ResourceLayer::getGroupId, groupIds)
                .select(ResourceLayer::getId, ResourceLayer::getName, ResourceLayer::getUuid, ResourceLayer::isVisible, ResourceLayer::getGroupId);

        Map<Long, List<ResourceLayerTreeVo>> layerMap = resourceLayerMapper.selectList(query)
                .stream().map(aLayer -> {
                    ResourceLayerTreeVo layer = new ResourceLayerTreeVo();
                    BeanUtils.copyProperties(aLayer, layer);

                    layer.setNodeType(ResourceLayerTreeVo.NodeType.LAYER);
                    layer.setParentId(aLayer.getGroupId());
                    return layer;
                }).collect(Collectors.groupingBy(ResourceLayerTreeVo::getParentId));

        return layerMap;
    }

    @Override
    public long create(ResourceLayerGroupCreateRequest request) {
        ResourceLayerGroup group = new ResourceLayerGroup();
        BeanUtils.copyProperties(request, group);
        group.setUuid(IdUtil.uuid());

        baseMapper.insert(group);

        return group.getId();
    }

    @Override
    public void modify(long id, ResourceLayerGroupModifyRequest request) {
        ResourceLayerGroup originGroup = baseMapper.selectById(id);
        if (originGroup == null) {
            throw new ServiceException("分组不存在");
        }

        Long parentId = request.getParentId();
        if (parentId == null) {
            ResourceLayerGroup parentGroup = baseMapper.selectById(id);
            if (parentGroup == null) {
                throw new ServiceException("上级分组不存在");
            }
        }

        ResourceLayerGroup group = new ResourceLayerGroup();
        BeanUtils.copyProperties(request, group);
        group.setId(id);

        baseMapper.updateById(group);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void remove(long id) {
        Set<Long> groupIds = getChildGroupIds(id);
        groupIds.add(id);

        for (Long groupId : groupIds) {
            resourceLayerMapper.delete(Wrappers.<ResourceLayer>lambdaQuery().eq(ResourceLayer::getGroupId, groupId));
            baseMapper.deleteById(id);
        }
    }

    private Set<Long> getChildGroupIds(long id) {
        Set<Long> groupIds = new LinkedHashSet<>();

        List<ResourceLayerGroup> groups = baseMapper.selectList(Wrappers.<ResourceLayerGroup>lambdaQuery()
                .select(ResourceLayerGroup::getId, ResourceLayerGroup::getParentId)
                .eq(ResourceLayerGroup::getParentId, id));

        for (ResourceLayerGroup group : groups) {
            Set<Long> childGroupIds = getChildGroupIds(group.getId());
            groupIds.addAll(childGroupIds);
        }

        return groupIds;
    }
}




