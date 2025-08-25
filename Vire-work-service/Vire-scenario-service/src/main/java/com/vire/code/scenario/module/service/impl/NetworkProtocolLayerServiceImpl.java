package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.model.NetworkProtocolLayer;
import com.vire.code.scenario.module.entity.form.NetworkProtocolLayerCreateRequest;
import com.vire.code.scenario.module.entity.form.NetworkProtocolLayerModifyRequest;
import com.vire.code.scenario.module.service.INetworkProtocolLayerService;
import com.vire.code.scenario.module.mapper.NetworkProtocolLayerMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;


@Service
public class NetworkProtocolLayerServiceImpl extends ServiceImpl<NetworkProtocolLayerMapper, NetworkProtocolLayer>
        implements INetworkProtocolLayerService {

    @Override
    public long create(NetworkProtocolLayerCreateRequest request) {
        NetworkProtocolLayer networkProtocolLayer = new NetworkProtocolLayer();
        BeanUtils.copyProperties(request, networkProtocolLayer);

        baseMapper.insert(networkProtocolLayer);

        return networkProtocolLayer.getId();
    }

    @Override
    public void modify(long id, NetworkProtocolLayerModifyRequest request) {
        NetworkProtocolLayer networkProtocolLayer = baseMapper.selectById(id);
        if (networkProtocolLayer == null) {
            throw new ServiceException("协议层不存在");
        }
        BeanUtils.copyProperties(request, networkProtocolLayer);
        networkProtocolLayer.setId(id);
        baseMapper.updateById(networkProtocolLayer);
    }

    @Override
    public void remove(long id) {
        baseMapper.deleteById(id);
    }

}




