package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.scenario.entity.form.DSConfigModifyRequest;
import com.vire.code.scenario.scenario.entity.model.DistributedSimulationConfig;
import com.vire.code.scenario.scenario.entity.vo.DSConfigVo;
import com.vire.code.scenario.scenario.entity.vo.DSNodeVo;

import java.io.IOException;

public interface IDistributedSimulationConfigService extends IService<DistributedSimulationConfig> {

    DSConfigVo getConfig(long scenarioId, String startupFile);

    DSNodeVo getNode(Long scenarioId);

    void dispatchScenario(long id) throws IOException;

    void modify(long id, DSConfigModifyRequest request);

    void remove(long id);

    String getEngineUrl(Long scenarioId);

}
