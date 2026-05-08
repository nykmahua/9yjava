package com.vire.code.scenario.version.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.feign.InnerUserFeign;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.base.feign.entity.form.MinioFileCopyRequest;
import com.vire.code.base.feign.entity.vo.MinioFileCommonVo;
import com.vire.code.base.minio.XMinioClient;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.base.utils.ResultHandleUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.model.Scenario;
import com.vire.code.scenario.scenario.entity.model.ScenarioHistory;
import com.vire.code.scenario.scenario.mapper.ScenarioMapper;
import com.vire.code.scenario.scenario.service.IScenarioHistoryService;
import com.vire.code.scenario.version.constant.VersionConstant;
import com.vire.code.scenario.version.entity.form.ScenarioVersionCreateRequest;
import com.vire.code.scenario.version.entity.form.ScenarioVersionSwitchRequest;
import com.vire.code.scenario.version.entity.form.ScenarioVersionSwitchV2Request;
import com.vire.code.scenario.version.entity.model.Version;
import com.vire.code.scenario.version.entity.vo.VersionVo;
import com.vire.code.scenario.version.mapper.VersionMapper;
import com.vire.code.scenario.version.service.VersionService;
import com.vire.code.utils.StringUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static com.vire.code.scenario.scenario.consts.Constants.SCENARIO_FILE_BUCKET;


@Service
public class VersionServiceImpl extends ServiceImpl<VersionMapper, Version> implements VersionService {

    private final String SCENARIO_RELEASE_BUCKET = "scenario-release";

    @Autowired
    private ScenarioMapper scenarioMapper;

    @Autowired
    private IScenarioHistoryService scenarioHistoryService;

    @Autowired
    private MinioFeignClient minioFeignClient;

    @Autowired
    private XMinioClient minioClient;

    @Autowired
    private InnerUserFeign userFeign;

    public List<VersionVo> getVersions(long businessId, int type, Long currentVersionId) {
        LambdaQueryWrapper<Version> query = Wrappers.<Version>lambdaQuery().
                eq(Version::getType, type).
                eq(Version::getBusinessId, businessId).
                orderByDesc(Version::getId);
        List<Version> versions = baseMapper.selectList(query);

        if (CollectionUtils.isEmpty(versions)) {
            return new ArrayList<>();
        }

        List<Long> userIds = versions.stream().map(Version::getPublisherId).collect(Collectors.toList());
        Map<Long, String> userNameMap =
                ResultHandleUtil.handle(() -> userFeign.userNameMap(userIds), "获取用户信息失败");

        List<Long> fileIds = versions.stream().map(Version::getArtifactFileId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        Map<Long, MinioFileCommonVo> fileInfoMap = minioClient.getMultiFileInfoAsMap(fileIds);

        return versions.stream().map(r -> {
            VersionVo vo = new VersionVo();
            vo.setId(r.getId());
            vo.setVersionNumber(r.getVersionNumber());
            vo.setChangeLog(r.getChangeLog());
            vo.setPublishTime(r.getPublishTime());
            String publisher = r.getPublisher();
            if (StringUtils.isBlank(publisher)) {
                vo.setPublisher(userNameMap.get(r.getPublisherId()));
            } else {
                vo.setPublisher(publisher);
            }
            vo.setCurrentVersion(currentVersionId != null && currentVersionId == r.getId());
            vo.setLatestVersion(versions.indexOf(r) == 0);

            MinioFileCommonVo fileInfo = fileInfoMap.get(r.getArtifactFileId());
            if (fileInfo != null) {
                vo.setArtifactSize(fileInfo.getSize());
            }
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public Map<Long, VersionVo> getVersions(List<Long> versionIds, int type) {
        if (CollectionUtils.isEmpty(versionIds)) {
            return new HashMap<>();
        }

        LambdaQueryWrapper<Version> query = Wrappers.<Version>lambdaQuery().
                eq(Version::getType, type).
                in(Version::getId, versionIds).
                orderByDesc(Version::getId);
        List<Version> versions = baseMapper.selectList(query);

        List<Long> userIds = versions.stream().map(Version::getPublisherId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, String> userNameMap =
                ResultHandleUtil.handle(() -> userFeign.userNameMap(userIds), "获取用户信息失败");

        List<Long> fileIds = versions.stream().map(Version::getArtifactFileId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        Map<Long, MinioFileCommonVo> fileInfoMap = minioClient.getMultiFileInfoAsMap(fileIds);

        Map<Long, VersionVo> versionMap = new HashMap<>();
        versions.forEach(v -> {
            VersionVo vo = new VersionVo();
            vo.setId(v.getId());
            vo.setVersionNumber(v.getVersionNumber());
            vo.setChangeLog(v.getChangeLog());
            vo.setPublishTime(v.getPublishTime());
            vo.setPublisher(v.getPublisher());
            if (StringUtils.isEmpty(v.getPublisher())) {
                vo.setPublisher(userNameMap.get(v.getPublisherId()));
            }

            MinioFileCommonVo fileInfo = fileInfoMap.get(v.getArtifactFileId());
            if (fileInfo != null) {
                vo.setArtifactSize(fileInfo.getSize() / 1024);
            }

            versionMap.put(v.getId(), vo);
        });

        return versionMap;
    }

    @Override
    public Version getVersion(Integer type, Long businessId, String versionNumber) {
        return baseMapper.selectOne(Wrappers.<Version>lambdaQuery()
                .eq(Version::getType, type)
                .eq(Version::getBusinessId, businessId)
                .eq(Version::getVersionNumber, versionNumber)
        );
    }

    @Override
    public long createScenarioVersion(long scenarioId, ScenarioVersionCreateRequest request) {
        Long versionId = createScenarioVersion(scenarioId, request.getVersionNumber(), request.getChangelog());

        Scenario scenarioUpdate = new Scenario();
        scenarioUpdate.setId(scenarioId);
        scenarioUpdate.setVersionId(versionId);
        scenarioMapper.updateById(scenarioUpdate);

        Scenario scenarioInfo = scenarioMapper.selectById(scenarioId);
        // 保存想定数据
        scenarioHistoryService.saveOrUpdateScenarioHistory(scenarioInfo);
        return versionId;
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

        // 查询历史数据
        ScenarioHistory scenarioHistory = scenarioHistoryService.selectByScenarioIdAndVersionId(scenarioId,version.getId());
        Scenario bean = BeanUtil.toBean(scenarioHistory, Scenario.class);
        bean.setId(scenarioId);
        bean.setFileId(artifactFile.getId());
        scenarioMapper.updateById(bean);
    }

    @Override
    public long createVersion(Version version) {
        baseMapper.insert(version);
        return version.getId();
    }

    @Override
    public void removeScenarioVersion(long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public void removeAllVersions(long businessId, int type) {
        baseMapper.delete(Wrappers.<Version>lambdaQuery()
                .eq(Version::getType, type).eq(Version::getBusinessId, businessId)
        );
    }


    private Long createScenarioVersion(Long scenarioId,String versionNumber,String changeLog) {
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
        version.setVersionNumber(versionNumber);
        version.setChangeLog(changeLog);
        version.setType(VersionConstant.TYPE_SCENARIO);
        version.setBusinessId(scenarioId);
        return createVersion(version);
    }
}




