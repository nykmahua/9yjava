package com.vire.code.scenario.module.service;

import com.vire.code.scenario.module.entity.form.NetworkProtocolLayerCreateRequest;
import com.vire.code.scenario.module.entity.form.NetworkProtocolLayerModifyRequest;
import com.vire.code.scenario.module.entity.model.NetworkProtocolLayer;
import com.baomidou.mybatisplus.extension.service.IService;


public interface INetworkProtocolLayerService extends IService<NetworkProtocolLayer> {

    long create(NetworkProtocolLayerCreateRequest request);

    void modify(long id, NetworkProtocolLayerModifyRequest request);

    void remove(long id);

}
