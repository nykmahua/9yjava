package com.vire.code.scenario.core.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.scenario.core.entity.form.scenario.external.ScenarioPlatformExternalLinkSearchRequest;
import com.vire.code.scenario.core.entity.form.scenario.external.ScenarioPlatformExternalLinkSaveRequest;
import com.vire.code.scenario.core.entity.form.scenario.external.ScenarioPlatformExternalLinkEditRequest;
import com.vire.code.scenario.core.entity.form.scenario.external.ScenarioPlatformExternalLinkDeleteRequest;
import com.vire.code.scenario.core.entity.form.scenario.scenario.GenerateScenarioSaveRequest;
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void savePlatformExternalLink(List<GenerateScenarioSaveRequest.PlatformModel> platformList, Map<String, ScenarioPlatform> platformMap, Map<Long, List<ScenarioPlatformComponent>> platformComponentMap, Map<String, ScenarioCommandChain> commandChainMap, Long scenarioId, Long versionId) {
        if (CollUtils.isEmpty(platformList)) {
            return;
        }
        List<ScenarioPlatformExternalLink> result = new ArrayList<>();
        for (GenerateScenarioSaveRequest.PlatformModel platformModel : platformList) {
            if (!platformMap.containsKey(platformModel.getPlatformName())) {
                throw new ServiceException("平台不存在:" + platformModel.getPlatformName());
            }
            GenerateScenarioSaveRequest.ComponentExternalLinkModel componentExternalLinkModel = platformModel.getComponentExternalLinkModel();
            if (ObjectUtil.isNull(componentExternalLinkModel)) {
                continue;
            }
            ScenarioPlatform scenarioPlatform = platformMap.get(platformModel.getPlatformName());

            // 发送到指挥链
            List<GenerateScenarioSaveRequest.ExternalLinkCommandChainModel> externalLinkCommandChainList = componentExternalLinkModel.getExternalLinkCommandChainList();
            saveExternalLinkCommandChain(externalLinkCommandChainList,scenarioPlatform.getId(),platformComponentMap,commandChainMap,scenarioId,versionId,result);

            // 发送到平台
            List<GenerateScenarioSaveRequest.ExternalLinkPlatformModel> externalLinkPlatformList = componentExternalLinkModel.getExternalLinkPlatformList();
            saveExternalLinkPlatform(externalLinkPlatformList,scenarioPlatform.getId(),platformMap,platformComponentMap,scenarioId,versionId,result);

            // 发送到指定IP
            List<GenerateScenarioSaveRequest.ExternalLinkAssignIPModel> externalLinkAssignIPList = componentExternalLinkModel.getExternalLinkAssignIPList();
            saveExternalLinkAssignIP(externalLinkAssignIPList,scenarioPlatform.getId(),platformComponentMap,scenarioId,versionId,result);

            // 发送到组
            List<GenerateScenarioSaveRequest.ExternalLinkGroupModel> externalLinkGroupList = componentExternalLinkModel.getExternalLinkGroupList();
            saveExternalLinkGroup(externalLinkGroupList,scenarioPlatform.getId(),platformComponentMap,scenarioId,versionId,result);
        }
        saveBatch(result);
    }

    private void saveExternalLinkGroup(List<GenerateScenarioSaveRequest.ExternalLinkGroupModel> externalLinkGroupList, Long platformId, Map<Long, List<ScenarioPlatformComponent>> platformComponentMap, Long scenarioId, Long versionId, List<ScenarioPlatformExternalLink> result) {
        if (CollUtils.isEmpty(externalLinkGroupList)) {
            return;
        }
        Map<String, Long> componentMap = validateAndGetPlatformComponentMap(platformComponentMap, platformId);
        for (GenerateScenarioSaveRequest.ExternalLinkGroupModel externalLinkGroupModel : externalLinkGroupList) {
            ScenarioPlatformExternalLink platformExternalLink = validateComponentExist(componentMap, externalLinkGroupModel.getProcessor(), externalLinkGroupModel.getSendEquipment());
            platformExternalLink.setExternalLinkType(ExternalLinkTypeEnum.GROUP.getExternalLinkType());
            platformExternalLink.setPlatformId(platformId);
            platformExternalLink.setScenarioId(scenarioId);
            platformExternalLink.setVersionId(versionId);

            // TODO 组
            result.add(platformExternalLink);
        }
    }

    private void saveExternalLinkAssignIP(List<GenerateScenarioSaveRequest.ExternalLinkAssignIPModel> externalLinkAssignIPList, Long platformId, Map<Long, List<ScenarioPlatformComponent>> platformComponentMap, Long scenarioId, Long versionId, List<ScenarioPlatformExternalLink> result) {
        if (CollUtils.isEmpty(externalLinkAssignIPList)) {
            return;
        }
        Map<String, Long> componentMap = validateAndGetPlatformComponentMap(platformComponentMap, platformId);
        for (GenerateScenarioSaveRequest.ExternalLinkAssignIPModel externalLinkAssignIPModel : externalLinkAssignIPList) {
            ScenarioPlatformExternalLink platformExternalLink = validateComponentExist(componentMap, externalLinkAssignIPModel.getProcessor(), externalLinkAssignIPModel.getSendEquipment());
            platformExternalLink.setExternalLinkType(ExternalLinkTypeEnum.ASSIGN_IP.getExternalLinkType());
            platformExternalLink.setPlatformId(platformId);
            platformExternalLink.setIpAddress(externalLinkAssignIPModel.getIpAddress());
            platformExternalLink.setScenarioId(scenarioId);
            platformExternalLink.setVersionId(versionId);
            result.add(platformExternalLink);
        }
    }

    private ScenarioPlatformExternalLink validateComponentExist(Map<String, Long> componentMap, String processor, String sendEquipment) {
        if (!componentMap.containsKey(processor) || !componentMap.containsKey(sendEquipment)) {
            throw new ServiceException("平台设备不存在");
        }
        Long processorId = componentMap.get(processor);
        Long sendEquipmentId = componentMap.get(sendEquipment);

        ScenarioPlatformExternalLink platformExternalLink = new ScenarioPlatformExternalLink();
        platformExternalLink.setProcessorId(processorId);
        platformExternalLink.setTransmittingEquipment(sendEquipmentId);
        return platformExternalLink;
    }

    private void saveExternalLinkPlatform(List<GenerateScenarioSaveRequest.ExternalLinkPlatformModel> externalLinkPlatformList, Long platformId, Map<String, ScenarioPlatform> platformMap, Map<Long, List<ScenarioPlatformComponent>> platformComponentMap,Long scenarioId,Long versionId,List<ScenarioPlatformExternalLink> result) {
        if (CollUtils.isEmpty(externalLinkPlatformList)) {
            return;
        }
        Map<String, Long> componentMap = validateAndGetPlatformComponentMap(platformComponentMap, platformId);
        for (GenerateScenarioSaveRequest.ExternalLinkPlatformModel externalLinkPlatformModel : externalLinkPlatformList) {
            if (!componentMap.containsKey(externalLinkPlatformModel.getProcessor()) ||
                    !componentMap.containsKey(externalLinkPlatformModel.getSendEquipment())) {
                throw new ServiceException("组件不存在");
            }
            if (!platformMap.containsKey(externalLinkPlatformModel.getPurposePlatform())) {
                throw new ServiceException("平台:" + externalLinkPlatformModel.getPurposePlatform() + "不存在");
            }
            ScenarioPlatform scenarioPlatform = platformMap.get(externalLinkPlatformModel.getPurposePlatform());
            Map<String, Long> purposeComponentMap = validateAndGetPlatformComponentMap(platformComponentMap, scenarioPlatform.getId());
            if (!purposeComponentMap.containsKey(externalLinkPlatformModel.getReceiveEquipment())) {
                throw new ServiceException("组件不存在");
            }
            Long receiveEquipmentId = purposeComponentMap.get(externalLinkPlatformModel.getReceiveEquipment());

            Long processorId = componentMap.get(externalLinkPlatformModel.getProcessor());
            Long sendEquipment = componentMap.get(externalLinkPlatformModel.getSendEquipment());

            ScenarioPlatformExternalLink platformExternalLink = new ScenarioPlatformExternalLink();
            platformExternalLink.setExternalLinkType(ExternalLinkTypeEnum.PLATFORM.getExternalLinkType());
            platformExternalLink.setScenarioId(scenarioId);
            platformExternalLink.setVersionId(versionId);
            platformExternalLink.setPlatformId(platformId);
            platformExternalLink.setProcessorId(processorId);
            platformExternalLink.setTransmittingEquipment(sendEquipment);
            platformExternalLink.setPurposePlatform(scenarioPlatform.getId());
            platformExternalLink.setReceivingEquipment(receiveEquipmentId);
            result.add(platformExternalLink);
        }
    }

    private void saveExternalLinkCommandChain(List<GenerateScenarioSaveRequest.ExternalLinkCommandChainModel> externalLinkCommandChainList, Long platformId, Map<Long, List<ScenarioPlatformComponent>> platformComponentMap, Map<String, ScenarioCommandChain> commandChainMap,Long scenarioId,Long versionId,List<ScenarioPlatformExternalLink> result) {
        if (CollUtils.isEmpty(externalLinkCommandChainList)) {
            return;
        }
        Map<String, Long> componentMap = validateAndGetPlatformComponentMap(platformComponentMap, platformId);
        for (GenerateScenarioSaveRequest.ExternalLinkCommandChainModel externalLinkCommandChainModel : externalLinkCommandChainList) {
            if (!componentMap.containsKey(externalLinkCommandChainModel.getProcessor()) ||
                    !componentMap.containsKey(externalLinkCommandChainModel.getSendEquipment()) ||
                    !componentMap.containsKey(externalLinkCommandChainModel.getReceiveEquipment())) {
                throw new ServiceException("平台设备" + externalLinkCommandChainModel.getProcessor() + "或" + externalLinkCommandChainModel.getSendEquipment() + "或" + externalLinkCommandChainModel.getReceiveEquipment() + "不存在");
            }
            if (!commandChainMap.containsKey(externalLinkCommandChainModel.getCommandChain())) {
                throw new ServiceException("指挥链:" + externalLinkCommandChainModel.getCommandChain() + "不存在");
            }
            Long processorId = componentMap.get(externalLinkCommandChainModel.getProcessor());
            Long sendEquipmentId = componentMap.get(externalLinkCommandChainModel.getSendEquipment());
            Long receiveEquipmentId = componentMap.get(externalLinkCommandChainModel.getReceiveEquipment());

            ScenarioCommandChain scenarioCommandChain = commandChainMap.get(externalLinkCommandChainModel.getCommandChain());

            ScenarioPlatformExternalLink platformExternalLink = new ScenarioPlatformExternalLink();
            platformExternalLink.setExternalLinkType(ExternalLinkTypeEnum.COMMAND_CHAIN.getExternalLinkType());
            platformExternalLink.setScenarioId(scenarioId);
            platformExternalLink.setVersionId(versionId);
            platformExternalLink.setPlatformId(platformId);
            platformExternalLink.setProcessorId(processorId);
            platformExternalLink.setTransmittingEquipment(sendEquipmentId);
            platformExternalLink.setCommandChainId(scenarioCommandChain.getId());
            platformExternalLink.setCommandLevel(externalLinkCommandChainModel.getCommandLevel());
            platformExternalLink.setReceivingEquipment(receiveEquipmentId);
            result.add(platformExternalLink);
        }
    }

    private Map<String,Long> validateAndGetPlatformComponentMap(Map<Long, List<ScenarioPlatformComponent>> platformComponentMap,Long platformId) {
        if (!platformComponentMap.containsKey(platformId)) {
            throw new ServiceException("平台组件不存在");
        }
        List<ScenarioPlatformComponent> platformComponents = platformComponentMap.get(platformId);
        return CollUtils.listToMap(platformComponents, ScenarioPlatformComponent::getComponentName, ScenarioPlatformComponent::getId);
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
            if (commandChainMap.containsKey(externalLinkInfo.getCommandChainId())) {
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
