package com.vire.code.scenario.core.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.scenario.core.entity.form.scenario.external.ScenarioPlatformExternalLinkSearchRequest;
import com.vire.code.scenario.core.entity.form.scenario.external.ScenarioPlatformExternalLinkSaveRequest;
import com.vire.code.scenario.core.entity.form.scenario.external.ScenarioPlatformExternalLinkEditRequest;
import com.vire.code.scenario.core.entity.form.scenario.external.ScenarioPlatformExternalLinkDeleteRequest;
import com.vire.code.scenario.core.entity.model.scenario.*;
import com.vire.code.scenario.core.entity.vo.scenario.external.ScenarioPlatformExternalLinkVO;
import com.vire.code.scenario.core.entity.vo.scenario.external.ScenarioPlatformExternalLinkInfoVO;
import com.vire.code.scenario.core.enums.ExternalLinkTypeEnum;
import com.vire.code.scenario.core.mapper.scenario.ScenarioPlatformExternalLinkMapper;
import com.vire.code.scenario.core.service.*;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.springframework.stereotype.Service;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.base.utils.PageConvertUtil;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 想定平台外部链接服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-03 12:19:04
 */
@Service
public class ScenarioPlatformExternalLinkServiceImpl extends ServiceImpl<ScenarioPlatformExternalLinkMapper, ScenarioPlatformExternalLink> implements IScenarioPlatformExternalLinkService {

    @Resource
    private ScenarioCache scenarioCache;

    @Resource
    private IScenarioPlatformComponentService platformComponentService;

    @Resource
    private IScenarioCommandChainService commandChainService;

    @Resource
    private IScenarioPlatformService platformService;

    @Resource
    private IScenarioNetworkConfigService networkConfigService;

    @Override
    public ScenarioPlatformExternalLinkInfoVO getInfo(Long scenarioId,Long platformId) {
        List<ScenarioPlatformExternalLink> scenarioPlatformExternalLinkList = selectListByScenarioIdAndPlatformId(scenarioId,platformId);
        List<ScenarioPlatformExternalLinkInfoVO> result = buildScenarioPlatformExternalLinkInfoVO(scenarioId, scenarioPlatformExternalLinkList);
        return CollUtils.isEmpty(result) ? null : result.get(0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(ScenarioPlatformExternalLinkSaveRequest request) {
        delete(request.getScenarioId(),request.getPlatformId());

        Long versionId = scenarioCache.getCurrentVersionId(request.getScenarioId());

        List<ScenarioPlatformExternalLink> saveList = new ArrayList<>();
        handlerScenarioPlatformExternalLinkSaveInfoRequest(request.getCommandChain(),request.getScenarioId(),versionId,request.getPlatformId(),ExternalLinkTypeEnum.COMMAND_CHAIN.getExternalLinkType(),saveList);
        handlerScenarioPlatformExternalLinkSaveInfoRequest(request.getPlatform(),request.getScenarioId(),versionId,request.getPlatformId(),ExternalLinkTypeEnum.PLATFORM.getExternalLinkType(),saveList);
        handlerScenarioPlatformExternalLinkSaveInfoRequest(request.getAssignIP(),request.getScenarioId(),versionId,request.getPlatformId(),ExternalLinkTypeEnum.ASSIGN_IP.getExternalLinkType(),saveList);
        handlerScenarioPlatformExternalLinkSaveInfoRequest(request.getGroup(),request.getScenarioId(),versionId,request.getPlatformId(),ExternalLinkTypeEnum.GROUP.getExternalLinkType(),saveList);
        saveBatch(saveList);
    }

    @Override
    public void delete(Long scenarioId,Long platformId) {
        LambdaQueryWrapper<ScenarioPlatformExternalLink> queryWrapper = buildLambdaQueryWrapper(scenarioId, platformId);
        remove(queryWrapper);
    }

    @Override
    public Map<Long, ScenarioPlatformExternalLinkInfoVO> selectMapByScenarioId(Long scenarioId) {
        List<ScenarioPlatformExternalLink> platformExternalLinks = selectListByScenarioId(scenarioId);
        List<ScenarioPlatformExternalLinkInfoVO> externalLinkInfoVOS = buildScenarioPlatformExternalLinkInfoVO(scenarioId, platformExternalLinks);
        return CollUtils.listToMap(externalLinkInfoVOS,ScenarioPlatformExternalLinkInfoVO::getPlatformId);
    }

    private LambdaQueryWrapper<ScenarioPlatformExternalLink> buildLambdaQueryWrapper(Long scenarioId,Long platformId) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
        return Wrappers.lambdaQuery(ScenarioPlatformExternalLink.class)
                .eq(ScenarioPlatformExternalLink::getScenarioId,scenarioId)
                .eq(ObjectUtil.isNotNull(platformId),ScenarioPlatformExternalLink::getPlatformId,platformId)
                .eq(ScenarioPlatformExternalLink::getVersionId,versionId);
    }

    private List<ScenarioPlatformExternalLink> selectListByScenarioId(Long scenarioId) {
        return selectListByScenarioIdAndPlatformId(scenarioId,null);
    }

    private List<ScenarioPlatformExternalLink> selectListByScenarioIdAndPlatformId(Long scenarioId, Long platformId) {
        LambdaQueryWrapper<ScenarioPlatformExternalLink> queryWrapper = buildLambdaQueryWrapper(scenarioId, platformId);
        return list(queryWrapper);
    }

    private List<ScenarioPlatformExternalLinkInfoVO> buildScenarioPlatformExternalLinkInfoVO(Long scenarioId,List<ScenarioPlatformExternalLink> scenarioPlatformExternalLinkList) {
        if (CollUtils.isEmpty(scenarioPlatformExternalLinkList)) {
            return null;
        }
        List<ScenarioPlatformExternalLinkInfoVO> result = new ArrayList<>();
        ScenarioPlatformExternalLinkInfoVO scenarioPlatformExternalLinkInfoVO;

        // 处理器
        Set<Long> processorId = CollUtils.mapToSet(scenarioPlatformExternalLinkList,ScenarioPlatformExternalLink::getProcessorId);
        // 发送设备 ID
        Set<Long> transmitEquipmentId = CollUtils.mapToSet(scenarioPlatformExternalLinkList, ScenarioPlatformExternalLink::getTransmittingEquipment);
        // 指挥链
        Set<Long> commandChainId = CollUtils.mapToSet(scenarioPlatformExternalLinkList, ScenarioPlatformExternalLink::getCommandChainId);
        // 接收设备
        Set<Long> receiveEquipmentId = CollUtils.mapToSet(scenarioPlatformExternalLinkList, ScenarioPlatformExternalLink::getReceivingEquipment);
        // 目的平台
        Set<Long> purposePlatformId = CollUtils.mapToSet(scenarioPlatformExternalLinkList, ScenarioPlatformExternalLink::getPurposePlatform);
        // 组
        Set<Long> groupId = CollUtils.mapToSet(scenarioPlatformExternalLinkList, ScenarioPlatformExternalLink::getExternalLinkGroup);

        // 查询设备数据
        processorId.addAll(transmitEquipmentId);
        processorId.addAll(receiveEquipmentId);
        Map<Long,ScenarioPlatformComponent> platformComponentMap = platformComponentService.selectMapByScenarioAndComponentId(scenarioId,processorId);
        // 查询指挥链数据
        Map<Long, ScenarioCommandChain> commandChainMap = commandChainService.selectMapByScenarioAndCommandChainId(scenarioId,commandChainId);
        // 查询平台数据
        Map<Long, ScenarioPlatform> platformMap = platformService.selectMapByScenarioIdAndPlatformId(scenarioId,purposePlatformId);
        // 查询网络配置数据
        Map<Long, ScenarioNetworkConfig> networkConfigMap = networkConfigService.selectMapByScenarioIdAndNetworkConfigId(scenarioId,groupId);

        Map<Long, Map<String, List<ScenarioPlatformExternalLink>>> externalLinkMap = scenarioPlatformExternalLinkList.stream().collect(Collectors.groupingBy(ScenarioPlatformExternalLink::getPlatformId, Collectors.groupingBy(ScenarioPlatformExternalLink::getExternalLinkType)));

        for (Map.Entry<Long, Map<String, List<ScenarioPlatformExternalLink>>> entry : externalLinkMap.entrySet()) {
            // 平台 ID
            Long platformId = entry.getKey();
            scenarioPlatformExternalLinkInfoVO = new ScenarioPlatformExternalLinkInfoVO();
            scenarioPlatformExternalLinkInfoVO.setPlatformId(platformId);
            Set<Long> processorIdSet = new HashSet<>();
            scenarioPlatformExternalLinkInfoVO.setProcessorIdSet(processorIdSet);
            result.add(scenarioPlatformExternalLinkInfoVO);

            Map<String, List<ScenarioPlatformExternalLink>> platformExternalLinkMap = entry.getValue();

            for (Map.Entry<String, List<ScenarioPlatformExternalLink>> externalLinkEntry : platformExternalLinkMap.entrySet()) {

                String key = externalLinkEntry.getKey();
                List<ScenarioPlatformExternalLink> platformExternalLinks = externalLinkEntry.getValue();
                List<ScenarioPlatformExternalLinkInfoVO.ScenarioPlatformExternalLinkInfo> externalLinkInfos = BeanUtil.copyToList(platformExternalLinks, ScenarioPlatformExternalLinkInfoVO.ScenarioPlatformExternalLinkInfo.class);
                // 填充名称
                handlerExternalLinkInfoName(externalLinkInfos,platformComponentMap,commandChainMap,platformMap,networkConfigMap);

                processorIdSet.addAll(CollUtils.mapToSet(externalLinkInfos, ScenarioPlatformExternalLinkInfoVO.ScenarioPlatformExternalLinkInfo::getProcessorId));

                if (ExternalLinkTypeEnum.COMMAND_CHAIN.getExternalLinkType().equals(key)) {
                    scenarioPlatformExternalLinkInfoVO.setCommandChain(externalLinkInfos);
                } else if (ExternalLinkTypeEnum.PLATFORM.getExternalLinkType().equals(key)) {
                    scenarioPlatformExternalLinkInfoVO.setPlatform(externalLinkInfos);
                }else if (ExternalLinkTypeEnum.ASSIGN_IP.getExternalLinkType().equals(key)) {
                    scenarioPlatformExternalLinkInfoVO.setAssignIP(externalLinkInfos);
                }else if (ExternalLinkTypeEnum.GROUP.getExternalLinkType().equals(key)) {
                    scenarioPlatformExternalLinkInfoVO.setGroup(externalLinkInfos);
                }
            }
        }
        return result;
    }

    private void handlerExternalLinkInfoName(List<ScenarioPlatformExternalLinkInfoVO.ScenarioPlatformExternalLinkInfo> externalLinkInfos, Map<Long, ScenarioPlatformComponent> platformComponentMap, Map<Long, ScenarioCommandChain> commandChainMap, Map<Long, ScenarioPlatform> platformMap, Map<Long, ScenarioNetworkConfig> networkConfigMap) {
        if (CollUtils.isEmpty(externalLinkInfos)) {
            return;
        }
        for (ScenarioPlatformExternalLinkInfoVO.ScenarioPlatformExternalLinkInfo externalLinkInfo : externalLinkInfos) {
            // 处理器名称
            if (platformComponentMap.containsKey(externalLinkInfo.getProcessorId())) {
                ScenarioPlatformComponent platformComponent = platformComponentMap.get(externalLinkInfo.getProcessorId());
                externalLinkInfo.setProcessorName(platformComponent.getComponentName());
            }
            // 发送设备名称
            if (platformComponentMap.containsKey(externalLinkInfo.getTransmittingEquipment())) {
                ScenarioPlatformComponent platformComponent = platformComponentMap.get(externalLinkInfo.getTransmittingEquipment());
                externalLinkInfo.setTransmittingEquipmentName(platformComponent.getComponentName());
            }
            // 指挥链
            if (platformComponentMap.containsKey(externalLinkInfo.getCommandChainId())) {
                ScenarioCommandChain scenarioCommandChain = commandChainMap.get(externalLinkInfo.getCommandChainId());
                externalLinkInfo.setCommandChainName(scenarioCommandChain.getCommandChainName());
            }
            // 接收设备
            if (platformComponentMap.containsKey(externalLinkInfo.getReceivingEquipment())) {
                ScenarioPlatformComponent platformComponent = platformComponentMap.get(externalLinkInfo.getReceivingEquipment());
                externalLinkInfo.setReceivingEquipmentName(platformComponent.getComponentName());
            }
            // 目的平台
            if (platformMap.containsKey(externalLinkInfo.getPurposePlatform())) {
                ScenarioPlatform scenarioPlatform = platformMap.get(externalLinkInfo.getPurposePlatform());
                externalLinkInfo.setPurposePlatformName(scenarioPlatform.getPlatformName());
            }
            // 组
            if (networkConfigMap.containsKey(externalLinkInfo.getGroup())) {
                ScenarioNetworkConfig scenarioNetworkConfig = networkConfigMap.get(externalLinkInfo.getGroup());
                externalLinkInfo.setGroupName(scenarioNetworkConfig.getNetworkName());
            }
        }
    }

    private void handlerScenarioPlatformExternalLinkSaveInfoRequest(List<ScenarioPlatformExternalLinkSaveRequest.ScenarioPlatformExternalLinkSaveInfoRequest> requestList,Long scenarioId, Long versionId,Long platformId,String externalLinkType,List<ScenarioPlatformExternalLink> saveList) {
        if (CollUtils.isEmpty(requestList)) {
            return;
        }
        List<ScenarioPlatformExternalLink> scenarioPlatformExternalLinks = BeanUtil.copyToList(requestList, ScenarioPlatformExternalLink.class);
        scenarioPlatformExternalLinks.forEach(item -> {
            item.setScenarioId(scenarioId);
            item.setVersionId(versionId);
            item.setPlatformId(platformId);
            item.setExternalLinkType(externalLinkType);
        });
        saveList.addAll(scenarioPlatformExternalLinks);
    }

}
