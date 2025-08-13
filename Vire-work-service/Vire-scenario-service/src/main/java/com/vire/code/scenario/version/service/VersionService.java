package com.vire.code.scenario.version.service;

import com.vire.code.scenario.version.entity.form.ScenarioVersionCreateRequest;
import com.vire.code.scenario.version.entity.form.ScenarioVersionSwitchRequest;
import com.vire.code.scenario.version.entity.model.Version;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.version.entity.vo.ScenarioVersionGetResp;

import java.util.List;


public interface VersionService extends IService<Version> {

    List<ScenarioVersionGetResp> getScenarioVersions(long scenarioId);

    void createScenarioVersion(long scenarioId, ScenarioVersionCreateRequest request);

    void switchScenarioVersion(long scenarioId, ScenarioVersionSwitchRequest request);

    void createVersion(Version version);

    void removeScenarioVersion(long id);

}
