package com.vire.code.scenario.core.service.impl;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.entity.form.scenario.chain.ScenarioCommandChainAddForm;
import com.vire.code.scenario.core.entity.form.scenario.chain.ScenarioCommandChainDeleteForm;
import com.vire.code.scenario.core.entity.form.scenario.chain.ScenarioCommandChainEditForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.GenerateScenarioSaveRequest;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioCommandChain;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioCommandChainPlatform;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatform;
import com.vire.code.scenario.core.entity.vo.scenario.chain.ScenarioCommandChainListVO;
import com.vire.code.scenario.core.mapper.scenario.ScenarioCommandChainMapper;
import com.vire.code.scenario.core.service.IScenarioCommandChainPlatformService;
import com.vire.code.scenario.core.service.IScenarioCommandChainService;
import com.vire.code.scenario.core.service.IScenarioPlatformService;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.util.*;

/**
 * <p>
 * 指挥链表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-17 15:01:36
 */
@Service
public class ScenarioCommandChainServiceImpl extends ServiceImpl<ScenarioCommandChainMapper, ScenarioCommandChain> implements IScenarioCommandChainService {

    @Resource
    private IScenarioCommandChainPlatformService commandChainPlatformService;

    @Resource
    private IScenarioPlatformService scenarioPlatformService;

    @Resource
    private ScenarioCache scenarioCache;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editChainCommand(ScenarioCommandChainEditForm para) {

        List<ScenarioCommandChainEditForm.CommanderChain> relationList = para.getRelationList();
        if (CollUtils.isEmpty(relationList)) {
            throw new ServiceException("指挥链平台数据为空");
        }
        Long scenarioId = para.getScenarioId();
        Long commandChainId = para.getCommandChainId();
        Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
        List<Long> platformIdList = CollUtils.mapToList(relationList, ScenarioCommandChainEditForm.CommanderChain::getPlatformId);
        // 删除本次保存平台在其他指挥链信息
        commandChainPlatformService.deleteOtherCommandChain(platformIdList,commandChainId,scenarioId);
        commandChainPlatformService.deleteByCommandChainIdAndScenarioId(commandChainId,scenarioId);

        for (ScenarioCommandChainEditForm.CommanderChain commanderChain : relationList) {
            commandChainPlatformService.saveChainPlatform(commanderChain.getCommander(),commanderChain.getPlatformId(),para.getCommandChainId(),scenarioId,versionId);
        }
    }

    @Override
    public List<ScenarioCommandChainListVO> selectChainCommandByScenarioId(Long scenarioId) {

        initDefault(scenarioId);

        List<ScenarioCommandChain> chainCommandList = selectListByScenarioId(scenarioId);
        // 所有平台
        List<ScenarioPlatform> scenarioPlatformList = scenarioPlatformService.selectListByScenarioId(scenarioId);
        Map<Long, ScenarioPlatform> platformMap = CollUtils.listToMap(scenarioPlatformList, ScenarioPlatform::getId);

        Map<Long,List<ScenarioCommandChainPlatform>> chainPlatformMap = commandChainPlatformService.selectMapByScenarioId(scenarioId);

        List<ScenarioCommandChainListVO> result = new ArrayList<>();
        ScenarioCommandChainListVO chainCommandListVO;
        for (ScenarioCommandChain chainCommand : chainCommandList) {
            chainCommandListVO = new ScenarioCommandChainListVO();
            result.add(chainCommandListVO);
            chainCommandListVO.setId(chainCommand.getId());
            chainCommandListVO.setCommandChainName(chainCommand.getCommandChainName());

            List<ScenarioCommandChainListVO.CommandChain> commandChainList = new ArrayList<>();
            chainCommandListVO.setSubChains(commandChainList);

            handlerChildrenCommandChainPlatform(scenarioId,chainCommand,chainPlatformMap,platformMap,scenarioPlatformList,commandChainList);
        }
        return result;
    }

    private void handlerChildrenCommandChainPlatform(Long scenarioId,ScenarioCommandChain chainCommand, Map<Long, List<ScenarioCommandChainPlatform>> chainPlatformMap, Map<Long, ScenarioPlatform> platformMap,List<ScenarioPlatform> scenarioPlatformList, List<ScenarioCommandChainListVO.CommandChain> commandChainList) {
        List<ScenarioCommandChainPlatform> commandChainPlatforms = chainPlatformMap.get(chainCommand.getId());
        // 获取已分配平台
        List<ScenarioPlatform> allocatedPlatform = getAllocatedPlatform(commandChainPlatforms, scenarioId);
        // 计算未分配平台
        List<ScenarioPlatform> notAllocatedPlatform = CollUtils.diffByKey(scenarioPlatformList, allocatedPlatform, ScenarioPlatform::getPlatformName);
        handlerNotAllocatedPlatform(notAllocatedPlatform,commandChainList);
        List<ScenarioCommandChainPlatform> rootCommandChainList = CollUtils.filterToList(commandChainPlatforms, item -> ObjectUtil.isNull(item.getCommander()));
        List<ScenarioCommandChainPlatform> childrenCommandChainList = CollUtils.filterToList(commandChainPlatforms, item -> ObjectUtil.isNotNull(item.getCommander()));
        Map<Long, List<ScenarioCommandChainPlatform>> childrenCommandChainMap = CollUtils.groupBy(childrenCommandChainList, ScenarioCommandChainPlatform::getCommander);

        ScenarioCommandChainListVO.CommandChain commandChain;
        for (ScenarioCommandChainPlatform scenarioCommandChainPlatform : rootCommandChainList) {
            commandChain = new ScenarioCommandChainListVO.CommandChain();
            commandChainList.add(commandChain);
            ScenarioPlatform platform = platformMap.getOrDefault(scenarioCommandChainPlatform.getPlatformId(), new ScenarioPlatform());
            commandChain.setRootName(platform.getPlatformName());

            List<ScenarioCommandChainListVO.Platform> platformList = new ArrayList<>();
            commandChain.setPlatformList(platformList);

            ScenarioCommandChainListVO.Platform plat = new ScenarioCommandChainListVO.Platform();
            platformList.add(plat);
            plat.setPlatformId(platform.getId());
            plat.setPlatformName(platform.getPlatformName());

            if (!childrenCommandChainMap.containsKey(scenarioCommandChainPlatform.getPlatformId())) {
                continue;
            }
            doHandlerChildrenCommandChainPlatform(childrenCommandChainMap,platformMap,scenarioCommandChainPlatform.getPlatformId(),platformList);
        }
    }

    private void doHandlerChildrenCommandChainPlatform(Map<Long, List<ScenarioCommandChainPlatform>> childrenCommandChainMap,Map<Long, ScenarioPlatform> platformMap, Long platformId, List<ScenarioCommandChainListVO.Platform> platformList) {
        List<ScenarioCommandChainPlatform> commandChainPlatformList = childrenCommandChainMap.get(platformId);
        if (CollUtils.isEmpty(commandChainPlatformList)) {
            return;
        }
        // 一级子级
        ScenarioCommandChainListVO.Platform plat;
        ScenarioPlatform platform;
        for (ScenarioCommandChainPlatform commandChainPlatform : commandChainPlatformList) {
            plat = new ScenarioCommandChainListVO.Platform();
            platformList.add(plat);
            plat.setPlatformId(commandChainPlatform.getPlatformId());
            plat.setCommander(commandChainPlatform.getCommander());

            platform = platformMap.getOrDefault(commandChainPlatform.getPlatformId(), new ScenarioPlatform());
            plat.setPlatformName(platform.getPlatformName());

            platform = platformMap.getOrDefault(commandChainPlatform.getCommander(), new ScenarioPlatform());
            plat.setPlatformCommander(platform.getPlatformName());

            // 递归查询子级
            doHandlerChildrenCommandChainPlatform(childrenCommandChainMap,platformMap,commandChainPlatform.getPlatformId(),platformList);
        }
    }

    private void handlerNotAllocatedPlatform(List<ScenarioPlatform> notAllocatedPlatform, List<ScenarioCommandChainListVO.CommandChain> commandChainList) {

        ScenarioCommandChainListVO.CommandChain commandChain = new ScenarioCommandChainListVO.CommandChain();
        commandChainList.add(commandChain);
        commandChain.setRootName("unallocated platform");

        List<ScenarioCommandChainListVO.Platform> result = new ArrayList<>();
        commandChain.setPlatformList(result);
        ScenarioCommandChainListVO.Platform platform;
        for (ScenarioPlatform scenarioPlatform : notAllocatedPlatform) {
            platform = new ScenarioCommandChainListVO.Platform();
            result.add(platform);
            platform.setPlatformName(scenarioPlatform.getPlatformName());
            platform.setPlatformId(scenarioPlatform.getId());
        }
    }

    @Override
    public List<ScenarioCommandChain> selectListByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<ScenarioCommandChain> queryWrapper = buildLambdaQueryWrapper(scenarioId,null);
        return list(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(ScenarioCommandChainDeleteForm scenarioCommandChainDeleteForm) {
        removeById(scenarioCommandChainDeleteForm.getId());
        commandChainPlatformService.deleteByCommandChainIdAndScenarioId(scenarioCommandChainDeleteForm.getId(),scenarioCommandChainDeleteForm.getScenarioId());
    }

    @Override
    public void save(ScenarioCommandChainAddForm scenarioCommandChainAddForm) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioCommandChainAddForm.getScenarioId());
        validateNameExist(scenarioCommandChainAddForm.getScenarioId(),scenarioCommandChainAddForm.getCommandChainName(),null);
        ScenarioCommandChain scenarioCommandChain = BeanUtil.toBean(scenarioCommandChainAddForm, ScenarioCommandChain.class);
        scenarioCommandChain.setVersionId(versionId);
        save(scenarioCommandChain);

        // 保存指挥链平台数据
        commandChainPlatformService.saveChainPlatform(null,scenarioCommandChainAddForm.getCommander(),scenarioCommandChain.getId(),scenarioCommandChainAddForm.getScenarioId(),versionId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copy(Long scenarioId, Long newScenarioId, Long versionId) {
        List<ScenarioCommandChain> scenarioCommandChains = selectListByScenarioId(scenarioId);
        for (ScenarioCommandChain scenarioCommandChain : scenarioCommandChains) {
            Long commandChainId = scenarioCommandChain.getId();
            scenarioCommandChain.reset();
            scenarioCommandChain.setScenarioId(newScenarioId);
            scenarioCommandChain.setVersionId(versionId);
            save(scenarioCommandChain);
            commandChainPlatformService.copy(scenarioId,newScenarioId,versionId,commandChainId,scenarioCommandChain.getId());
        }
    }

    @Override
    public Map<Long, ScenarioCommandChain> selectMapByScenarioAndCommandChainId(Long scenarioId, Collection<Long> commandChainId) {
        LambdaQueryWrapper<ScenarioCommandChain> queryWrapper = buildLambdaQueryWrapper(scenarioId, null);
        queryWrapper.in(ScenarioCommandChain::getId,commandChainId);
        List<ScenarioCommandChain> scenarioCommandChains = list(queryWrapper);
        return CollUtils.listToMap(scenarioCommandChains,ScenarioCommandChain::getId);
    }

    @Override
    public void saveCommandChain(List<GenerateScenarioSaveRequest.CommandChainModel> commandChainList, Map<String, ScenarioPlatform> platformMap, Long scenarioId, Long versionId) {
        if (CollUtils.isEmpty(commandChainList)) {
            return;
        }
        for (GenerateScenarioSaveRequest.CommandChainModel commandChainModel : commandChainList) {
            ScenarioCommandChain scenarioCommandChain = BeanUtil.toBean(commandChainModel, ScenarioCommandChain.class);
            scenarioCommandChain.setScenarioId(scenarioId);
            scenarioCommandChain.setVersionId(versionId);
            save(scenarioCommandChain);

            // 保存指挥链平台信息
            GenerateScenarioSaveRequest.CommandChainPlatformModel commandChainPlatformModel = commandChainModel.getCommandChainPlatformModel();
            commandChainPlatformService.saveCommandChainPlatform(commandChainPlatformModel,platformMap,scenarioCommandChain.getId(),scenarioId,versionId);
        }
    }

    @Override
    public Map<String, ScenarioCommandChain> selectMapByScenario(Long scenarioId) {
        List<ScenarioCommandChain> scenarioCommandChains = selectListByScenarioId(scenarioId);
        return CollUtils.listToMap(scenarioCommandChains,ScenarioCommandChain::getCommandChainName);
    }

    private void validateNameExist(Long scenarioId,String commandChainName, Long id) {
        LambdaQueryWrapper<ScenarioCommandChain> queryWrapper = buildLambdaQueryWrapper(scenarioId, commandChainName);
        queryWrapper.ne(ObjectUtil.isNotNull(id),ScenarioCommandChain::getId,id);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("指挥链名称重复");
        }
    }

    private void initDefault(Long scenarioId) {
        LambdaQueryWrapper<ScenarioCommandChain> queryWrapper = buildLambdaQueryWrapper(scenarioId,"default");
        if (count(queryWrapper) > 0) {
            return;
        }
        Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
        ScenarioCommandChain chainCommand = new ScenarioCommandChain();
        chainCommand.setCommandChainName("default");
        chainCommand.setScenarioId(scenarioId);
        chainCommand.setVersionId(versionId);
        save(chainCommand);
    }

    private List<ScenarioPlatform> getAllocatedPlatform(List<ScenarioCommandChainPlatform> chainCommandPlatformList, Long scenarioId) {
        if (CollUtils.isEmpty(chainCommandPlatformList)) {
            return new ArrayList<>();
        }
        List<Long> platformIdList = CollUtils.mapToList(chainCommandPlatformList, ScenarioCommandChainPlatform::getPlatformId);
        return scenarioPlatformService.selectListByScenarioIdAndPlatformId(scenarioId,platformIdList);

    }

    private LambdaQueryWrapper<ScenarioCommandChain> buildLambdaQueryWrapper(Long scenarioId,String commandChainName) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
        return Wrappers.lambdaQuery(ScenarioCommandChain.class)
                .eq(ScenarioCommandChain::getScenarioId, scenarioId)
                .eq(ScenarioCommandChain::getVersionId,versionId)
                .eq(StrUtils.isNotBlank(commandChainName),ScenarioCommandChain::getCommandChainName,commandChainName);
    }
}
