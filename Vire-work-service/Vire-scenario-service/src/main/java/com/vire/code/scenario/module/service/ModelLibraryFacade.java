package com.vire.code.scenario.module.service;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.FileUtils;
import com.vire.code.scenario.module.entity.form.model.version.ModelVersionReleaseRequest;
import com.vire.code.scenario.module.entity.form.model.version.ModelVersionSearchRequest;
import com.vire.code.scenario.module.entity.form.model.version.ModelVersionSwitchRequest;
import com.vire.code.scenario.module.entity.model.ModelLibrary;
import com.vire.code.scenario.module.entity.model.ModelVersion;
import com.vire.code.scenario.module.utils.LocalCacheUtil;
import com.vire.code.scenario.scenario.entity.form.LinkModelLibraryOnEditReq;
import com.vire.code.scenario.scenario.entity.model.Scenario;
import com.vire.code.scenario.scenario.entity.model.ScenarioLibraryLink;
import com.vire.code.scenario.scenario.mapper.ScenarioLibraryLinkMapper;
import com.vire.code.scenario.scenario.service.IScenarioService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
public class ModelLibraryFacade {

    @Resource
    private IModelVersionService modelVersionService;

    @Resource
    private IModelLibraryService modelLibraryService;

    @Resource
    private IScenarioService scenarioService;

    @Resource
    private ScenarioLibraryLinkMapper scenarioLibraryLinkMapper;

    /**
     * 发布版本
     * @param request 请求
     */
    public void release(ModelVersionReleaseRequest request) throws IOException {
        String outputDir = LocalCacheUtil.obtainModelLibraryCacheRandomPath();

        ModelLibrary modelLibrary = modelLibraryService.validateExist(request.getLibraryId());

        // 获取目前使用路径
        String localPath = modelLibrary.getLocalPath();
        // 新目录
        Path newPath = Paths.get(outputDir, modelLibrary.getNameEn());
        String targetPath = newPath.toAbsolutePath().toString();
        // copy
        FileUtils.copyAllFile(localPath,targetPath);

        ModelVersion modelVersion = new ModelVersion();
        modelVersion.setVersionName(request.getVersionName());
        modelVersion.setModelLibraryId(request.getLibraryId());
        modelVersion.setLocalPath(targetPath);
        modelVersionService.save(modelVersion);

        // 更改模型库使用路径
        modelLibrary.setLocalPath(localPath);
        modelLibrary.setVersionId(modelVersion.getId());
        modelLibraryService.updateById(modelLibrary);

        syncScenarioLinkModelLibrary(request.getLibraryId());
    }

    /**
     * 切换本本
     * @param request 请求数据
     */
    public void switchVersion(ModelVersionSwitchRequest request) {
        ModelLibrary modelLibrary = modelLibraryService.validateExist(request.getLibraryId());
        ModelVersion modelVersion = modelVersionService.validateExist(request.getVersionId());

        modelLibrary.setVersionId(modelVersion.getId());
        modelLibrary.setLocalPath(modelVersion.getLocalPath());
        modelLibraryService.updateById(modelLibrary);

        syncScenarioLinkModelLibrary(request.getLibraryId());
    }

    public void syncScenarioLinkModelLibrary(Long libraryId) {
        // 查询
        LambdaQueryWrapper<ScenarioLibraryLink> queryWrapper = Wrappers.lambdaQuery(ScenarioLibraryLink.class)
                .eq(ScenarioLibraryLink::getLibraryId, libraryId);
        List<ScenarioLibraryLink> libraryLinkList = scenarioLibraryLinkMapper.selectList(queryWrapper);

        // 没有使用该模型库的想定,返回
        if (CollUtils.isEmpty(libraryLinkList)) {
            return;
        }
        for (ScenarioLibraryLink scenarioLibraryLink : libraryLinkList) {
            Scenario scenario = scenarioService.getById(scenarioLibraryLink.getScenarioId());
            if (ObjectUtil.isNull(scenario)) {
                continue;
            }
            String scenarioEditId = scenarioService.open(scenario.getId(), scenario.getUsedStartTxt(), null);

            LinkModelLibraryOnEditReq request = new LinkModelLibraryOnEditReq();
            request.setScenarioEditId(scenarioEditId);

            LinkModelLibraryOnEditReq.LinkParam linkParam = new LinkModelLibraryOnEditReq.LinkParam();
            linkParam.setLibraryId(scenarioLibraryLink.getLibraryId());
            request.setLibraryLink(Collections.singletonList(linkParam));
            scenarioService.linkModelLibraryOnEdit(request);
        }
    }


    /**
     * 获取下一个版本名称
     * @param searchRequest 查询请求
     * @return 版本名称
     */
    public String getVersionName(ModelVersionSearchRequest searchRequest) {
        ModelLibrary modelLibrary = modelLibraryService.validateExist(searchRequest.getLibraryId());
        // 获取模型库版本数量
        Integer count = modelVersionService.selectCountByLibraryId(searchRequest.getLibraryId());
        count = count == 0 ? 1 : count + 1;
        return generateVersionName("v",count,modelLibrary.getId());
    }

    public String generateVersionName(String versionNamePrefix,Integer count,Long libraryId) {
        String versionName = versionNamePrefix + count;
        Boolean exist = modelVersionService.validateNameExist(versionName,libraryId);
        // 存在递归调用获取
        if (exist) {
            return generateVersionName(versionNamePrefix,count + 1,libraryId);
        }
        return versionName;
    }
}
