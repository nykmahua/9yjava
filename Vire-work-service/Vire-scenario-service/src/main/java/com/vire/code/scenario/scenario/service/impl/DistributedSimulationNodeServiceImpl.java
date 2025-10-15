package com.vire.code.scenario.scenario.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.convert.IDSNodeConvert;
import com.vire.code.scenario.scenario.entity.form.DSNodeCreateRequest;
import com.vire.code.scenario.scenario.entity.form.DSNodeModifyRequest;
import com.vire.code.scenario.scenario.entity.model.DistributedSimulationNode;
import com.vire.code.scenario.scenario.mapper.DistributedSimulationNodeMapper;
import com.vire.code.scenario.scenario.service.IDistributedSimulationNodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DistributedSimulationNodeServiceImpl extends ServiceImpl<DistributedSimulationNodeMapper, DistributedSimulationNode>
        implements IDistributedSimulationNodeService {

    @Autowired
    private IDSNodeConvert dsNodeConvert;

    @Override
    public long create(long configId, DSNodeCreateRequest request) {
        DistributedSimulationNode entity = dsNodeConvert.toEntity(request);
        entity.setConfigId(configId);
        baseMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public void modify(long id, DSNodeModifyRequest request) {
        DistributedSimulationNode node = baseMapper.selectById(id);
        if (node == null) {
            throw new ServiceException("仿真节点不存在");
        }

        DistributedSimulationNode entity = dsNodeConvert.toEntity(request);
        entity.setId(node.getId());
        baseMapper.updateById(entity);
    }

    @Override
    public void remove(long id) {
        baseMapper.deleteById(id);
    }
}




