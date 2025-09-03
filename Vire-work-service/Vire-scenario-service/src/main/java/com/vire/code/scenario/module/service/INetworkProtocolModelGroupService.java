package com.vire.code.scenario.module.service;

import com.vire.code.scenario.module.entity.form.NetworkProtocolModelGroupCreateRequest;
import com.vire.code.scenario.module.entity.form.NetworkProtocolModelGroupModifyRequest;
import com.vire.code.scenario.module.entity.model.NetworkProtocolModelGroup;
import com.baomidou.mybatisplus.extension.service.IService;


public interface INetworkProtocolModelGroupService extends IService<NetworkProtocolModelGroup> {

    long create(NetworkProtocolModelGroupCreateRequest request);

    void modify(long id, NetworkProtocolModelGroupModifyRequest request);

    void remove(long id);

}
