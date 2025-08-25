package com.vire.code.scenario.module.service;

import com.vire.code.scenario.module.entity.form.NetworkProtocolModelCreateRequest;
import com.vire.code.scenario.module.entity.form.NetworkProtocolModelGetResponse;
import com.vire.code.scenario.module.entity.form.NetworkProtocolModelModifyRequest;
import com.vire.code.scenario.module.entity.form.NetworkProtocolModelTreeGetResponse;
import com.vire.code.scenario.module.entity.model.NetworkProtocolModel;
import com.baomidou.mybatisplus.extension.service.IService;


public interface INetworkProtocolModelService extends IService<NetworkProtocolModel> {

    NetworkProtocolModelTreeGetResponse getTree(String keyword);

    NetworkProtocolModelGetResponse getModel(Long id);

    long create(NetworkProtocolModelCreateRequest request);

    void modify(long id, NetworkProtocolModelModifyRequest request);

    void remove(long id);

}
