package com.vire.code.scenario.module.service;

import com.vire.code.scenario.module.entity.form.*;
import com.vire.code.scenario.module.entity.model.NetworkProtocol;
import com.baomidou.mybatisplus.extension.service.IService;


public interface INetworkProtocolService extends IService<NetworkProtocol> {

    NetworkProtocolTreeGetResponse getTree(String keyword);

    long create(NetworkProtocolCreateRequest request);

    void modify(long id, NetworkProtocolModifyRequest request);

    void remove(long id);

}
