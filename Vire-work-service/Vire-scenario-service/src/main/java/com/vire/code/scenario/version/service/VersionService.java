package com.vire.code.scenario.version.service;

import com.vire.code.scenario.version.entity.form.ScenarioVersionCreateRequest;
import com.vire.code.scenario.version.entity.form.ScenarioVersionSwitchRequest;
import com.vire.code.scenario.version.entity.model.Version;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.version.entity.vo.ScenarioVersionGetResp;
import com.vire.code.scenario.version.entity.vo.VersionVo;

import java.util.List;
import java.util.Map;


public interface VersionService extends IService<Version> {

    List<ScenarioVersionGetResp> getScenarioVersions(long scenarioId);

    Map<Long, VersionVo> getVersions(List<Long> versionIds, int type);

    void createScenarioVersion(long scenarioId, ScenarioVersionCreateRequest request);

    void switchScenarioVersion(long scenarioId, ScenarioVersionSwitchRequest request);

    void createVersion(Version version);

    void removeScenarioVersion(long id);

}
