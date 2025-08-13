package com.vire.code.scenario.version.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.feign.InnerUserFeign;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.base.feign.entity.form.MinioFileCopyRequest;
import com.vire.code.base.feign.entity.vo.MinioFileCommonVo;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.base.utils.ResultHandleUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.version.constant.VersionConstant;
import com.vire.code.scenario.version.entity.form.ScenarioVersionCreateRequest;
import com.vire.code.scenario.version.entity.form.ScenarioVersionSwitchRequest;
import com.vire.code.scenario.version.entity.model.Version;
import com.vire.code.scenario.version.entity.vo.ScenarioVersionGetResp;
import com.vire.code.scenario.version.service.VersionService;
import com.vire.code.scenario.version.mapper.VersionMapper;
import com.vire.code.scenario.scenario.entity.model.Scenario;
import com.vire.code.scenario.scenario.mapper.ScenarioMapper;
import com.vire.code.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.vire.code.scenario.scenario.consts.Constants.SCENARIO_FILE_BUCKET;


@Service
public class VersionServiceImpl extends ServiceImpl<VersionMapper, Version> implements VersionService {

    private final String SCENARIO_RELEASE_BUCKET = "scenario-release";

    @Autowired
    private ScenarioMapper scenarioMapper;

    @Autowired
    private MinioFeignClient minioFeignClient;

    @Autowired
    private InnerUserFeign userFeign;


    @Override
    public List<ScenarioVersionGetResp> getScenarioVersions(long scenarioId) {
        LambdaQueryWrapper<Version> query = Wrappers.<Version>lambdaQuery().
                eq(Version::getType, VersionConstant.TYPE_SCENARIO).
                eq(Version::getBusinessId, scenarioId);
        List<Version> versions = baseMapper.selectList(query);

        List<Long> userIds = versions.stream().map(Version::getPublisherId).collect(Collectors.toList());
        Map<Long, String> userNameMap =
                ResultHandleUtil.handle(() -> userFeign.userNameMap(userIds), "获取用户信息失败");

        return versions.stream().map(r -> {
            ScenarioVersionGetResp vo = new ScenarioVersionGetResp();
            vo.setId(r.getId());
            vo.setVersionNumber(r.getVersionNumber());
            vo.setChangeLog(r.getChangeLog());
            vo.setPublishTime(r.getPublishTime());
            vo.setPublisher(userNameMap.get(r.getPublisherId()));
            vo.setCurrentVersion(true);
            vo.setLatestVersion(true);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public void createScenarioVersion(long scenarioId, ScenarioVersionCreateRequest request) {
        Scenario scenario = scenarioMapper.selectById(scenarioId);
        if (scenario == null) {
            throw new ServiceException("想定不存在");
        }

        String uuid = StringUtils.getUUID();
        MinioFileCopyRequest fileCopyRequest = new MinioFileCopyRequest();
        fileCopyRequest.setFileId(scenario.getFileId());
        fileCopyRequest.setBucket(SCENARIO_RELEASE_BUCKET);
        fileCopyRequest.setFileName(uuid + ".zip");
        MinioFileCommonVo artifactFile = ResultHandleUtil.handle(() ->
                minioFeignClient.copy(fileCopyRequest), "保存想定文件失败");

        Version version = new Version();
        version.setArtifactFileId(artifactFile.getId());
        version.setPublisherId(LoginUtil.currentUserId());
        version.setPublishTime(LocalDateTime.now());
        version.setVersionNumber(request.getVersionNumber());
        version.setChangeLog(request.getChangelog());
        version.setType(VersionConstant.TYPE_SCENARIO);
        version.setBusinessId(scenarioId);


        createVersion(version);
    }

    @Override
    public void switchScenarioVersion(long scenarioId, ScenarioVersionSwitchRequest request) {
        Scenario scenario = scenarioMapper.selectById(scenarioId);
        if (scenario == null) {
            throw new ServiceException("想定不存在");
        }

        Version version = baseMapper.selectById(request.getVersionId());
        if (version == null) {
            throw new ServiceException("版本不存在");
        }

        Long artifactFileId = version.getArtifactFileId();
        if (artifactFileId == null) {
            throw new ServiceException("版本想定文件不存在");
        }

        String uuid = StringUtils.getUUID();
        MinioFileCopyRequest fileCopyRequest = new MinioFileCopyRequest();
        fileCopyRequest.setFileId(artifactFileId);
        fileCopyRequest.setBucket(SCENARIO_FILE_BUCKET);
        fileCopyRequest.setFileName(uuid + ".zip");
        MinioFileCommonVo artifactFile = ResultHandleUtil.handle(() ->
                minioFeignClient.copy(fileCopyRequest), "保存想定文件失败");

        scenario.setFileId(artifactFile.getId());
        scenarioMapper.updateById(scenario);
    }

    @Override
    public void createVersion(Version version) {
        baseMapper.insert(version);
    }

    @Override
    public void removeScenarioVersion(long id) {
        baseMapper.deleteById(id);
    }
}




