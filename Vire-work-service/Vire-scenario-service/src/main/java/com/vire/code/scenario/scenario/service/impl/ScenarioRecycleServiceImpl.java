package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vire.code.base.components.ApplicationContext;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.entity.vo.Result;
import com.vire.code.enums.SystemErrorType;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.model.ModelLibrary;
import com.vire.code.scenario.module.service.IModelLibraryService;
import com.vire.code.scenario.scenario.entity.model.Group;
import com.vire.code.scenario.scenario.entity.model.Scenario;
import com.vire.code.scenario.scenario.entity.model.ScenarioLibraryLink;
import com.vire.code.scenario.scenario.mapper.ScenarioLibraryLinkMapper;
import com.vire.code.scenario.scenario.service.IGroupService;
import com.vire.code.scenario.scenario.service.IScenarioRecycleService;
import com.vire.code.scenario.scenario.service.IScenarioService;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * @author liaojc
 * @date 2024/8/29 11:16
 */
@Service
@Slf4j
public class ScenarioRecycleServiceImpl implements IScenarioRecycleService {

    @Autowired
    @Lazy
    private IScenarioService scenarioService;

    @Autowired
    private IGroupService groupService;

    @Autowired
    private MinioFeignClient minioFeignClient;

    @Autowired
    private IModelLibraryService modelLibraryService;

    /**
     * 从回收站恢复想定场景
     *
     * @param scenarioId
     * @param userId     操作人
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recover(Long scenarioId, Long userId) {
        Scenario scenario = scenarioService.getById(scenarioId);
        if (Objects.isNull(scenario)) {
            throw new ServiceException(SystemErrorType.SYSTEM_ERROR, "想定场景获取失败");
        }
        Long groupId = scenario.getGroupId();
        Group group = groupService.getById(groupId);
        if (Objects.isNull(group)) {
            throw new ServiceException(SystemErrorType.SYSTEM_ERROR, "项目库获取失败");
        }

        Integer isCase = scenario.getIsCase();
        // 恢复场景数据
        String scenarioName = scenario.getScenarioName();
        LambdaQueryWrapper<Scenario> queryWrapper = new LambdaQueryWrapper<Scenario>()
                .select(Scenario::getId)
                .eq(Scenario::getScenarioName, scenarioName)
                .eq(Scenario::getIsCase, isCase)
                .eq(Scenario::getGroupId, groupId)
                .eq(Scenario::getIsDelete, CommonConstants.FALSE);
        List<Scenario> list = scenarioService.list(queryWrapper);
        if (CollectionUtil.isNotEmpty(list)) {
            // 场景名称重复, 不能恢复
            throw new ServiceException("场景名称重复, 不能恢复该场景");
        }

        Scenario update = new Scenario();
        update.setId(scenario.getId());
        update.setIsDelete(CommonConstants.FALSE);
        scenarioService.updateById(update);

        // 恢复项目库数据
        String groupName = group.getName();
        Group oldGroup = groupService.getById(scenario.getGroupId());
        if (Objects.equals(oldGroup.getIsDelete(), CommonConstants.TRUE)) {
            // 如果场景关联的想定库已被删除, 则尝试恢复想定库
            LambdaQueryWrapper<Group> groupLambdaQueryWrapper = new LambdaQueryWrapper<Group>()
                    .select(Group::getId)
                    .eq(Group::getName, groupName)
                    .eq(Group::getIsDelete, CommonConstants.FALSE);
            if (CollectionUtil.isNotEmpty(groupService.list(groupLambdaQueryWrapper))) {
                // 想定库名称重复不能恢复
                throw new ServiceException("项目库名称重复, 不能恢复该场景关联的项目库");
            }
            Group updateG = new Group();
            updateG.setId(groupId);
            updateG.setIsDelete(CommonConstants.FALSE);
            groupService.updateById(updateG);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePermanently(Long scenarioId, Long userId) {
        Scenario scenario = scenarioService.getById(scenarioId);
        if (Objects.isNull(scenario)) {
            log.warn("想定场景不存在, {}", scenarioId);
        } else {
            // 彻底删除场景数据
            scenarioService.removeById(scenarioId);
            // 删除封面和fileId
            if (scenario.getFileId() != null) {
                Result<String> deleteScenario = minioFeignClient.delete(scenario.getFileId());
                if (deleteScenario.isFail()) {
                    log.warn("删除想定文件失败：{}", scenario.getFileId());
                }
            }

            if (StringUtils.isNotBlank(scenario.getCoverUrl())) {
                Result<String> deleteCoverFile = minioFeignClient.deleteByFullPath(scenario.getCoverUrl());
                if (deleteCoverFile.isFail()) {
                    String coverUrl = scenario.getCoverUrl();
                    log.warn("删除想定封面失败：{}", coverUrl);
                }
            }
            // 删除想定关联的远程仓库
            ScenarioLibraryLinkMapper linkMapper = ApplicationContext.getBean(ScenarioLibraryLinkMapper.class);
            List<ScenarioLibraryLink> libraryLinkList = linkMapper.getByScenarioId(scenarioId);
            for (ScenarioLibraryLink link : libraryLinkList) {
                Long libraryId = link.getLibraryId();
                ModelLibrary library = modelLibraryService.getById(libraryId);
                if (Objects.nonNull(library)) {
                    ScenarioCacheUtil.removeLibraryBranch(scenarioId, library);
                }
            }

            Long groupId = scenario.getGroupId();
            // 彻底删除项目库数据
            // 应该判断项目是否还有场景, 没有则删除项目
            int count = scenarioService.count(new LambdaQueryWrapper<Scenario>().eq(Scenario::getGroupId, groupId));
            if (count <= 0) {
                groupService.removeById(groupId);
            }
        }
    }
}
