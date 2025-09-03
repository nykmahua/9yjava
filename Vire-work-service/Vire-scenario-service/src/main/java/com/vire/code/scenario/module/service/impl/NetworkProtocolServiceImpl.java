package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.form.NetworkProtocolCreateRequest;
import com.vire.code.scenario.module.entity.form.NetworkProtocolModifyRequest;
import com.vire.code.scenario.module.entity.form.NetworkProtocolTreeGetResponse;
import com.vire.code.scenario.module.entity.model.NetworkProtocol;
import com.vire.code.scenario.module.mapper.NetworkProtocolLayerMapper;
import com.vire.code.scenario.module.service.INetworkProtocolService;
import com.vire.code.scenario.module.mapper.NetworkProtocolMapper;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class NetworkProtocolServiceImpl extends ServiceImpl<NetworkProtocolMapper, NetworkProtocol>
        implements INetworkProtocolService {

    @Resource
    private NetworkProtocolLayerMapper networkProtocolLayerMapper;

    @Override
    public NetworkProtocolTreeGetResponse getTree(String keyword) {
        List<NetworkProtocolTreeGetResponse.Protocol> protocols = baseMapper
                .selectList(Wrappers.<NetworkProtocol>lambdaQuery().like(StringUtils.isNotBlank(keyword), NetworkProtocol::getName, keyword))
                .stream().map(p -> {
                    NetworkProtocolTreeGetResponse.Protocol protocol = new NetworkProtocolTreeGetResponse.Protocol();
                    BeanUtils.copyProperties(p, protocol);
                    return protocol;
                }).collect(Collectors.toList());

        List<NetworkProtocolTreeGetResponse.Layer> layers = networkProtocolLayerMapper.selectList(Wrappers.emptyWrapper())
                .stream().map(l -> {
                    NetworkProtocolTreeGetResponse.Layer layer = new NetworkProtocolTreeGetResponse.Layer();
                    BeanUtils.copyProperties(l, layer);
                    return layer;
                }).collect(Collectors.toList());

        Map<Long, List<NetworkProtocolTreeGetResponse.Protocol>> protocolMap = protocols.stream()
                .collect(Collectors.groupingBy(NetworkProtocolTreeGetResponse.Protocol::getLayerId));

        layers.forEach(layer -> layer.setProtocols(protocolMap.get(layer.getId())));

        NetworkProtocolTreeGetResponse resp = new NetworkProtocolTreeGetResponse();
        resp.setLayers(layers);

        return resp;
    }

    @Override
    public long create(NetworkProtocolCreateRequest request) {
        NetworkProtocol protocol = new NetworkProtocol();
        BeanUtils.copyProperties(request, protocol);

        baseMapper.insert(protocol);

        return protocol.getId();
    }

    @Override
    public void modify(long id, NetworkProtocolModifyRequest request) {
        NetworkProtocol networkProtocol = baseMapper.selectById(id);
        if (networkProtocol == null) {
            throw new ServiceException("协议不存在");
        }
        BeanUtils.copyProperties(request, networkProtocol);
        networkProtocol.setId(id);
        baseMapper.updateById(networkProtocol);
    }

    @Override
    public void remove(long id) {
        baseMapper.deleteById(id);
    }

}




