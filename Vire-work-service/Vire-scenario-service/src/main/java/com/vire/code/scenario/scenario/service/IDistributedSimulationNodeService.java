package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.scenario.entity.form.DSNodeCreateRequest;
import com.vire.code.scenario.scenario.entity.form.DSNodeModifyRequest;
import com.vire.code.scenario.scenario.entity.model.DistributedSimulationNode;


public interface IDistributedSimulationNodeService extends IService<DistributedSimulationNode> {

    long create(long configId, DSNodeCreateRequest request);

    void modify(long id, DSNodeModifyRequest request);

    void remove(long id);

}
