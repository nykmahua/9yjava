package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.form.*;
import com.vire.code.scenario.module.entity.model.*;
import com.vire.code.scenario.module.mapper.*;
import com.vire.code.scenario.module.service.INetworkProtocolModelProtocolService;
import com.vire.code.scenario.module.service.INetworkProtocolModelService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class NetworkProtocolModelServiceImpl extends ServiceImpl<NetworkProtocolModelMapper, NetworkProtocolModel>
        implements INetworkProtocolModelService {

    @Resource
    private NetworkProtocolModelGroupMapper networkProtocolModelGroupMapper;

    @Resource
    private INetworkProtocolModelProtocolService networkProtocolModelProtocolService;

    @Resource
    private NetworkProtocolModelProtocolMapper networkProtocolModelProtocolMapper;

    @Resource
    private NetworkProtocolMapper networkProtocolMapper;

    @Resource
    private NetworkProtocolLayerMapper networkProtocolLayerMapper;

    @Override
    public NetworkProtocolModelTreeGetResponse getTree(String keyword) {
        List<NetworkProtocolModelTreeGetResponse.Model> models = baseMapper
                .selectList(Wrappers.<NetworkProtocolModel>lambdaQuery().like(StringUtils.isNotBlank(keyword), NetworkProtocolModel::getName, keyword))
                .stream().map(m -> {
                    NetworkProtocolModelTreeGetResponse.Model model = new NetworkProtocolModelTreeGetResponse.Model();
                    BeanUtils.copyProperties(m, model);
                    return model;
                }).collect(Collectors.toList());

        List<NetworkProtocolModelTreeGetResponse.Group> groups = networkProtocolModelGroupMapper.selectList(Wrappers.emptyWrapper())
                .stream().map(g -> {
                    NetworkProtocolModelTreeGetResponse.Group group = new NetworkProtocolModelTreeGetResponse.Group();
                    BeanUtils.copyProperties(g, group);
                    return group;
                }).collect(Collectors.toList());

        Map<Long, List<NetworkProtocolModelTreeGetResponse.Model>> modelMap = models.stream()
                .collect(Collectors.groupingBy(NetworkProtocolModelTreeGetResponse.Model::getGroupId));

        groups.forEach(layer -> layer.setModels(modelMap.get(layer.getId())));

        NetworkProtocolModelTreeGetResponse resp = new NetworkProtocolModelTreeGetResponse();
        resp.setGroups(groups);

        return resp;
    }

    @Override
    public NetworkProtocolModelGetResponse getModel(Long id) {
        NetworkProtocolModelGetResponse resp = new NetworkProtocolModelGetResponse();

        List<NetworkProtocolModelProtocol> modelProtocols = networkProtocolModelProtocolMapper.selectList(Wrappers
                .<NetworkProtocolModelProtocol>lambdaQuery()
                .eq(NetworkProtocolModelProtocol::getModelId, id));

        Set<Long> layerIds = modelProtocols.stream().map(NetworkProtocolModelProtocol::getLayerId)
                .collect(Collectors.toSet());
        if (CollectionUtils.isEmpty(layerIds)) {
            resp.setLayers(Collections.emptyList());
            return resp;
        }

        List<NetworkProtocolModelGetResponse.Layer> layers = networkProtocolLayerMapper
                .selectList(Wrappers.<NetworkProtocolLayer>lambdaQuery().in(NetworkProtocolLayer::getId, layerIds))
                .stream().map(l -> {
                    NetworkProtocolModelGetResponse.Layer layer = new NetworkProtocolModelGetResponse.Layer();
                    BeanUtils.copyProperties(l, layer);
                    return layer;
                }).collect(Collectors.toList());

        Map<Long, NetworkProtocolModelGetResponse.Layer> layerMap = new HashMap<>();

        layers.forEach(l -> layerMap.put(l.getId(), l));

        List<NetworkProtocolModelGetResponse.Protocol> protocols = networkProtocolMapper
                .selectList(Wrappers.<NetworkProtocol>lambdaQuery().in(NetworkProtocol::getLayerId, layerIds))
                .stream().map(p -> {
                    NetworkProtocolModelGetResponse.Protocol protocol = new NetworkProtocolModelGetResponse.Protocol();
                    BeanUtils.copyProperties(p, protocol);
                    return protocol;
                }).collect(Collectors.toList());

        Map<Long, NetworkProtocolModelGetResponse.Protocol> protocolMap = new HashMap<>();
        protocols.forEach(p -> protocolMap.put(p.getId(), p));

        Map<Long, List<NetworkProtocolModelProtocol>> modelLayers =
                modelProtocols.stream().collect(Collectors.groupingBy(NetworkProtocolModelProtocol::getLayerId));

        List<NetworkProtocolModelGetResponse.Layer> layerList = new ArrayList<>();
        modelLayers.forEach((k, v) -> {
            NetworkProtocolModelGetResponse.Layer layer = layerMap.get(k);
            List<NetworkProtocolModelGetResponse.Protocol> protocolList = new ArrayList<>();
            for (NetworkProtocolModelProtocol mp : v) {
                protocolList.add(protocolMap.get(mp.getProtocolId()));
            }
            layer.setProtocols(protocolList);
            layerList.add(layer);
        });

        resp.setLayers(layerList);

        return resp;
    }

    @Override
    public long create(NetworkProtocolModelCreateRequest request) {
        NetworkProtocolModel model = new NetworkProtocolModel();
        BeanUtils.copyProperties(request, model);

        baseMapper.insert(model);

        createModelProtocol(model.getId(), null);

        return model.getId();
    }

    private void createModelProtocol(Long modelId, List<NetworkProtocolModelModifyRequest.Layer> layers) {
        if (CollectionUtils.isEmpty(layers)) {
            return;
        }

        List<NetworkProtocolModelProtocol> protocols = new ArrayList<>();
        for (NetworkProtocolModelModifyRequest.Layer layer : layers) {
            for (Long protocolId : layer.getProtocolIds()) {
                NetworkProtocolModelProtocol modelProtocol = new NetworkProtocolModelProtocol();
                modelProtocol.setLayerId(layer.getId());
                modelProtocol.setProtocolId(protocolId);
                modelProtocol.setModelId(modelId);
                protocols.add(modelProtocol);
            }
        }

        if (protocols.isEmpty()) {
            return;
        }

        networkProtocolModelProtocolService.saveBatch(protocols);
    }

    private void removeModelProtocol(long modelId) {
        networkProtocolModelProtocolMapper.delete(Wrappers.<NetworkProtocolModelProtocol>lambdaQuery()
                .eq(NetworkProtocolModelProtocol::getModelId, modelId));
    }

    @Override
    public void modify(long id, NetworkProtocolModelModifyRequest request) {
        NetworkProtocolModel model = baseMapper.selectById(id);
        if (model == null) {
            throw new ServiceException("模型不存在");
        }
        BeanUtils.copyProperties(request, model);
        model.setId(id);
        baseMapper.updateById(model);

        removeModelProtocol(model.getId());
        createModelProtocol(id, request.getLayers());
    }

    @Override
    public void remove(long id) {
        removeModelProtocol(id);
        baseMapper.deleteById(id);
    }

}




