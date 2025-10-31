package com.vire.code.scenario.scenario.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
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
        if (request.getAllowControlOthers()) {
            requireSingleMasterNode(configId, null);
        }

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
        if (request.getAllowControlOthers()) {
            requireSingleMasterNode(node.getConfigId(), id);
        }

        DistributedSimulationNode entity = dsNodeConvert.toEntity(request);
        entity.setId(node.getId());
        baseMapper.updateById(entity);
    }

    private void requireSingleMasterNode(long configId, Long nodeId) {
        LambdaQueryWrapper<DistributedSimulationNode> query = Wrappers.<DistributedSimulationNode>lambdaQuery().
                eq(DistributedSimulationNode::getAllowControlOthers, true).
                eq(DistributedSimulationNode::getConfigId, configId);
        if (nodeId != null) {
            query = query.ne(DistributedSimulationNode::getId, nodeId);
        }
        Integer count = baseMapper.selectCount(query);
        if (count > 0) {
            throw new ServiceException("主节点已存在");
        }
    }

    @Override
    public void remove(long id) {
        baseMapper.deleteById(id);
    }
}




