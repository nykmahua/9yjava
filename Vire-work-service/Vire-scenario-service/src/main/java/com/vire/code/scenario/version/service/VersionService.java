package com.vire.code.scenario.version.service;

import com.vire.code.scenario.version.entity.form.ScenarioVersionCreateRequest;
import com.vire.code.scenario.version.entity.form.ScenarioVersionSwitchRequest;
import com.vire.code.scenario.version.entity.form.ScenarioVersionSwitchV2Request;
import com.vire.code.scenario.version.entity.model.Version;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.version.entity.vo.VersionVo;

import java.util.List;
import java.util.Map;


public interface VersionService extends IService<Version> {

    List<VersionVo> getVersions(long businessId, int type, Long currentVersionId);

    Map<Long, VersionVo> getVersions(List<Long> versionIds, int type);

    Version getVersion(Integer type, Long businessId, String versionNumber);

    long createScenarioVersion(long scenarioId, ScenarioVersionCreateRequest request);

    void switchScenarioVersion(long scenarioId, ScenarioVersionSwitchRequest request);

    long createVersion(Version version);

    void removeScenarioVersion(long id);

    void removeAllVersions(long businessId, int type);
}
