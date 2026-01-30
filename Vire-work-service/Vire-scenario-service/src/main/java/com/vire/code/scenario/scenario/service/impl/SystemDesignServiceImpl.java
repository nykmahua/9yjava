package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.StopWatch;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.model.ParaModule;
import com.vire.code.scenario.module.entity.vo.CombatStatusTransitionDiagramInfoVO;
import com.vire.code.scenario.module.entity.vo.CombatStatusTransitionDiagramVO;
import com.vire.code.scenario.module.entity.vo.TopOperationConceptVO;
import com.vire.code.scenario.module.service.IParaModuleService;
import com.vire.code.scenario.scenario.entity.model.Scenario;
import com.vire.code.scenario.scenario.entity.model.ScenarioLibraryLink;
import com.vire.code.scenario.scenario.entity.vo.*;
import com.vire.code.scenario.scenario.mapper.ScenarioLibraryLinkMapper;
import com.vire.code.scenario.scenario.service.IPlatformService;
import com.vire.code.scenario.scenario.service.IScenarioService;
import com.vire.code.scenario.scenario.service.ISystemDesignService;
import com.vire.code.scenario.scenario.utils.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

@Slf4j
@Service
public class SystemDesignServiceImpl implements ISystemDesignService {

    @Resource
    private ScenarioLibraryLinkMapper scenarioLibraryLinkMapper;

    @Resource
    private IParaModuleService paraModuleService;

    @Resource
    private IPlatformService platformService;

    @Resource
    private IScenarioService scenarioService;


    @Override
    public List<TopOperationConceptVO> topOperationConceptMap(String scenarioEditId,Long scenarioId) {
        scenarioEditId = getScenarioEditId(scenarioEditId,scenarioId);
        List<CombatStatusVO> combatResourceFlow = getCombatResourceFlow(scenarioEditId);
        // 查询模型库 ID
        Long libraryId = getModuleLibraryId(scenarioEditId);
        List<TopOperationConceptVO> topOperationConceptList = BeanUtil.copyToList(combatResourceFlow, TopOperationConceptVO.class);
        return handlerSymbol(topOperationConceptList,libraryId);
    }

    @Override
    public CombatStatusTransitionDiagramInfoVO combatStatusTransitionDiagram(String scenarioEditId, Long scenarioId) {
        scenarioEditId = getScenarioEditId(scenarioEditId,scenarioId);
        CombatStatusTransitionDiagramInfoVO combatStatusTransitionDiagramInfoVO = new CombatStatusTransitionDiagramInfoVO();
        combatStatusTransitionDiagramInfoVO.setScenarioEditId(scenarioEditId);

        List<CombatStatusVO> combatResourceFlow = getCombatResourceFlow(scenarioEditId);
        List<CombatStatusTransitionDiagramVO> combatStatusTransitionDiagramList = buildCombatStatusTransitionDiagramVO(combatResourceFlow);
        combatStatusTransitionDiagramInfoVO.setCombatStatusTransitionDiagramList(combatStatusTransitionDiagramList);
        return combatStatusTransitionDiagramInfoVO;
    }

    @Override
    public List<CombatResourceFlowVO> combatResourceFlowDiagram(String scenarioEditId,Long scenarioId) {
        scenarioEditId = getScenarioEditId(scenarioEditId,scenarioId);
        List<CombatStatusVO> combatResourceFlow = getCombatResourceFlow(scenarioEditId);
        return buildCombatResourceFlowVO(combatResourceFlow);
    }

    private String getScenarioEditId(String scenarioEditId, Long scenarioId) {
        if (StrUtils.isNotBlank(scenarioEditId)) {
            return scenarioEditId;
        }
        if (ObjectUtil.isNull(scenarioId)) {
            throw new ServiceException("想定ID不能为空");
        }
        Scenario scenario = scenarioService.getById(scenarioId);
        return scenarioService.open(scenarioId,scenario.getUsedStartTxt(),null);
    }

    private List<CombatStatusTransitionDiagramVO> buildCombatStatusTransitionDiagramVO(List<CombatStatusVO> combatResourceFlow) {
        if (CollUtils.isEmpty(combatResourceFlow)) {
            return Collections.emptyList();
        }
        List<CombatStatusTransitionDiagramVO> result = new ArrayList<>();
        CombatStatusTransitionDiagramVO combatStatusTransitionDiagram;
        CombatStatusTransitionDiagramVO.Component component;
        for (CombatStatusVO combatStatusVO : combatResourceFlow) {
            combatStatusTransitionDiagram = BeanUtil.toBean(combatStatusVO, CombatStatusTransitionDiagramVO.class);
            combatStatusTransitionDiagram.setName(combatStatusVO.getPlatformName());
            result.add(combatStatusTransitionDiagram);
            JsonNode componentList = combatStatusVO.getComponentList();
            if (!componentList.has("处理器")) {
                continue;
            }
            List<CombatStatusTransitionDiagramVO.Component> componentResult = new ArrayList<>();
            JsonNode jsonNode = componentList.get("处理器");
            for (JsonNode node : jsonNode) {
                String text = node.get("name").asText();
                component = new CombatStatusTransitionDiagramVO.Component();
                component.setName(text);
                componentResult.add(component);
            }
            combatStatusTransitionDiagram.setChildren(componentResult);
        }
        return result;
    }

    private List<TopOperationConceptVO> handlerSymbol(List<TopOperationConceptVO> topOperationConceptList, Long libraryId) {
        if (ObjectUtil.isNull(libraryId) || CollUtils.isEmpty(topOperationConceptList)) {
            return topOperationConceptList;
        }
        List<String> platTypeList = CollUtils.mapToList(topOperationConceptList, TopOperationConceptVO::getPlatType);
        if (CollUtils.isEmpty(platTypeList)) {
            return topOperationConceptList;
        }

        Set<String> platTypeSet = new HashSet<>(platTypeList);
        LambdaQueryWrapper<ParaModule> queryWrapper = Wrappers.lambdaQuery(ParaModule.class)
                .in(ParaModule::getModule, platTypeSet)
                .eq(ParaModule::getLibraryId, libraryId)
                .eq(ParaModule::getIsDeleted,2);
        List<ParaModule> paraModuleList = paraModuleService.list(queryWrapper);
        if (CollUtils.isEmpty(paraModuleList)) {
            return topOperationConceptList;
        }
        Map<String, String> symbolMap = CollUtils.listToMap(paraModuleList, ParaModule::getModule, ParaModule::getSymbol);

        topOperationConceptList.forEach(item -> {
            if (symbolMap.containsKey(item.getPlatType())) {
                String symbol = symbolMap.get(item.getPlatType());
                item.setSymbol(symbol);
            }
        });

        return topOperationConceptList;
    }

    private Long getModuleLibraryId(String scenarioEditId) {
        Long scenarioId = ScenarioCacheUtil.getScenarioId(scenarioEditId);
        LambdaQueryWrapper<ScenarioLibraryLink> queryWrapper = Wrappers.lambdaQuery(ScenarioLibraryLink.class)
                .eq(ScenarioLibraryLink::getScenarioId, scenarioId);
        ScenarioLibraryLink scenarioLibraryLink = scenarioLibraryLinkMapper.selectOne(queryWrapper);

        return ObjectUtil.isNotNull(scenarioLibraryLink) ? scenarioLibraryLink.getLibraryId() : null;
    }


    private List<CombatResourceFlowVO> buildCombatResourceFlowVO(List<CombatStatusVO> combatResourceFlow) {
        List<CombatResourceFlowVO> result = new ArrayList<>();
        CombatResourceFlowVO combatResourceFlowVO;
        Map<String, List<CombatStatusVO>> sideMap = CollUtils.groupBy(combatResourceFlow, CombatStatusVO::getSide);

        List<CombatResourceFlowVO.Tree> platformTree;
        for (Map.Entry<String, List<CombatStatusVO>> entry : sideMap.entrySet()) {
            combatResourceFlowVO = new CombatResourceFlowVO();
            result.add(combatResourceFlowVO);
            String key = entry.getKey();
            combatResourceFlowVO.setSide(key);

            List<CombatStatusVO> value = entry.getValue();

            // 平台
            CombatResourceFlowVO.Tree tree;
            platformTree = new ArrayList<>();
            combatResourceFlowVO.setChildren(platformTree);

            // 组件
            List<CombatResourceFlowVO.Tree> children;
            for (CombatStatusVO combatStatusVO : value) {
                tree = new CombatResourceFlowVO.Tree();
                platformTree.add(tree);

                children = new ArrayList<>();
                tree.setChildren(children);
                String platformName = combatStatusVO.getPlatformName();
                tree.setName(platformName);

                JsonNode components = combatStatusVO.getComponentList();
                if (components.has("传感器")) {
                    JsonNode jsonNode = components.get("传感器");
                    appendComponentName("传感器-",jsonNode,children);
                }

                if (components.has("武器")) {
                    JsonNode weapon = components.get("武器");
                    appendComponentName("武器-",weapon,children);
                }

                if (components.has("推进器")) {
                    JsonNode mover = components.get("推进器");
                    appendComponentName("推进器-",mover,children);
                }

                if (components.has("通信")) {
                    JsonNode comm = components.get("通信");
                    appendComponentName("通信-",comm,children);
                }

                if (components.has("处理器")) {
                    JsonNode comm = components.get("处理器");
                    appendComponentName("处理器-",comm,children);
                }
            }
        }
        return result;
    }

    private void appendComponentName(String prefix,JsonNode jsonNode,List<CombatResourceFlowVO.Tree> children) {
        CombatResourceFlowVO.Tree tree;
        for (JsonNode node : jsonNode) {
            String name = node.get("name").asText();
            tree = new CombatResourceFlowVO.Tree();
            children.add(tree);

            String num = "";
            // 武器获取数量
            if (prefix.startsWith("武器")) {
                JsonNode dataJSON = node.get("data");
                JsonNode moduleParameters = dataJSON.get("moduleParameters");
                for (JsonNode moduleParameter : moduleParameters) {
                    String moduleParameterName = moduleParameter.get("name").asText();
                    // 获取武器最大弹药量
                    if ("maximumQuantity".equals(moduleParameterName)) {
                        num = "-数量" + moduleParameter.get("value").asText();
                    }
                }
            }
            tree.setName(prefix + name + num);
        }
    }

    private List<CombatStatusVO> getCombatResourceFlow(String scenarioEditId) {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start("统计获取平台以及组件耗时任务");
        StopWatch stopWatchPlatform = new StopWatch();
        stopWatchPlatform.start("统计获取平台耗时任务");
        List<CombatStatusVO> result = new ArrayList<>();
        CombatStatusVO combatStatusVO;
        String platformsJson = ScenarioNativeUtil.getInstance().GetPlatforms(ScenarioCacheUtil.getNativeId(scenarioEditId));
        List<PlatformVo> platformVoList = LibResultUtil.handleList(platformsJson, PlatformVo.class);
        stopWatchPlatform.stop();
        log.info("获取平台耗时：{}秒",stopWatchPlatform.getTotalTimeSeconds());

        Map<String, PlatformTypeVo> typeVoMap = platformService.getTypeVOMap(scenarioEditId);

        // 循环获取
        for (PlatformVo platformVo : platformVoList) {
            combatStatusVO = BeanUtil.toBean(platformVo,CombatStatusVO.class);
            result.add(combatStatusVO);
            PlatformTypeVo typeVo = typeVoMap.get(platformVo.getPlatType());
            if (typeVo != null) {
                combatStatusVO.setSpatialDomain(typeVo.getSpatialDomain());
            }

            combatStatusVO.setPlatformName(platformVo.getName());
            String detailJson = ScenarioNativeUtil.getInstance().GetPlatformWithComponent(ScenarioCacheUtil.getNativeId(scenarioEditId), platformVo.getName());
            PlatformDetailVo platformDetailVo = LibResultUtil.handleObject(detailJson, PlatformDetailVo.class);
            JsonNode components = platformDetailVo.getComponents();
            combatStatusVO.setComponentList(components);
        }
        stopWatch.stop();
        log.info("获取平台以及组件耗时:{}秒",stopWatch.getTotalTimeSeconds());
        return result;
    }
}
