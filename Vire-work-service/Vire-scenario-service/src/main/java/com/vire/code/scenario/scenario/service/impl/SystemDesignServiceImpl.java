package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.base.utils.CommonUtil;
import com.vire.code.base.utils.TreeUtil;
import com.vire.code.scenario.module.entity.model.ParaModule;
import com.vire.code.scenario.module.entity.vo.CombatStatusTransitionDiagramVO;
import com.vire.code.scenario.module.entity.vo.TopOperationConceptVO;
import com.vire.code.scenario.module.service.IParaModuleService;
import com.vire.code.scenario.scenario.entity.model.ScenarioLibraryLink;
import com.vire.code.scenario.scenario.entity.vo.*;
import com.vire.code.scenario.scenario.mapper.ScenarioLibraryLinkMapper;
import com.vire.code.scenario.scenario.service.IPlatformService;
import com.vire.code.scenario.scenario.service.ISystemDesignService;
import com.vire.code.scenario.scenario.utils.*;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

@Service
public class SystemDesignServiceImpl implements ISystemDesignService {

    @Resource
    private ScenarioLibraryLinkMapper scenarioLibraryLinkMapper;

    @Resource
    private IParaModuleService paraModuleService;

    @Resource
    private IPlatformService platformService;


    @Override
    public List<TopOperationConceptVO> topOperationConceptMap(String scenarioEditId) {
        List<CombatStatusVO> combatResourceFlow = getCombatResourceFlow(scenarioEditId);
        // 查询模型库 ID
        Long libraryId = getModuleLibraryId(scenarioEditId);
        List<TopOperationConceptVO> topOperationConceptList = BeanUtil.copyToList(combatResourceFlow, TopOperationConceptVO.class);
        return handlerSymbol(topOperationConceptList,libraryId);
    }

    @Override
    public List<CombatStatusTransitionDiagramVO> combatStatusTransitionDiagram(String scenarioEditId) {
        List<CombatStatusVO> combatResourceFlow = getCombatResourceFlow(scenarioEditId);
        return buildCombatStatusTransitionDiagramVO(combatResourceFlow);
    }

    @Override
    public List<CombatResourceFlowVO> combatResourceFlowDiagram(String scenarioEditId) {
        List<CombatStatusVO> combatResourceFlow = getCombatResourceFlow(scenarioEditId);
        return buildCombatResourceFlowVO(combatResourceFlow);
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
            combatResourceFlowVO.setPlatforms(platformTree);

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
        List<CombatStatusVO> result = new ArrayList<>();
        CombatStatusVO combatStatusVO;
        String platformsJson = ScenarioNativeUtil.getInstance().GetPlatforms(ScenarioCacheUtil.getNativeId(scenarioEditId));
        List<PlatformVo> platformVoList = LibResultUtil.handleList(platformsJson, PlatformVo.class);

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
        return result;
    }
}
