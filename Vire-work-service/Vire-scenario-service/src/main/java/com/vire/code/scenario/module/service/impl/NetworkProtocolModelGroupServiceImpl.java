package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.form.NetworkProtocolModelGroupCreateRequest;
import com.vire.code.scenario.module.entity.form.NetworkProtocolModelGroupModifyRequest;
import com.vire.code.scenario.module.entity.model.NetworkProtocolModelGroup;
import com.vire.code.scenario.module.service.INetworkProtocolModelGroupService;
import com.vire.code.scenario.module.mapper.NetworkProtocolModelGroupMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;


@Service
public class NetworkProtocolModelGroupServiceImpl extends ServiceImpl<NetworkProtocolModelGroupMapper, NetworkProtocolModelGroup>
        implements INetworkProtocolModelGroupService {

    @Override
    public long create(NetworkProtocolModelGroupCreateRequest request) {
        NetworkProtocolModelGroup group = new NetworkProtocolModelGroup();
        BeanUtils.copyProperties(request, group);

        baseMapper.insert(group);

        return group.getId();
    }

    @Override
    public void modify(long id, NetworkProtocolModelGroupModifyRequest request) {
        NetworkProtocolModelGroup group = baseMapper.selectById(id);
        if (group == null) {
            throw new ServiceException("模型组不存在");
        }
        BeanUtils.copyProperties(request, group);
        group.setId(id);
        baseMapper.updateById(group);
    }

    @Override
    public void remove(long id) {
        baseMapper.deleteById(id);
    }

}




