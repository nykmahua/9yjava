package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.scenario.module.entity.model.ParaModule;
import com.vire.code.scenario.module.service.IParaModuleService;
import com.vire.code.scenario.scenario.entity.model.ScenarioLibraryLink;
import com.vire.code.scenario.scenario.entity.vo.CombatResourceFlowVO;
import com.vire.code.scenario.scenario.entity.vo.CombatStatusVO;
import com.vire.code.scenario.scenario.entity.vo.PlatformDetailVo;
import com.vire.code.scenario.scenario.entity.vo.PlatformVo;
import com.vire.code.scenario.scenario.mapper.ScenarioLibraryLinkMapper;
import com.vire.code.scenario.scenario.service.ISystemDesignService;
import com.vire.code.scenario.scenario.utils.*;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

@Service
public class SystemDesignServiceImpl implements ISystemDesignService {

    @Resource
    private ScenarioLibraryLinkMapper scenarioLibraryLinkMapper;

    @Resource
    private IParaModuleService paraModuleService;


    @Override
    public List<CombatStatusVO> combatResourceFlow(String scenarioEditId) {
        List<CombatStatusVO> combatResourceFlow = getCombatResourceFlow(scenarioEditId);
        // 查询模型库 ID
        Long libraryId = getModuleLibraryId(scenarioEditId);
        return handlerSymbol(combatResourceFlow,libraryId);
    }

    @Override
    public List<CombatResourceFlowVO> combatStatusMap(String scenarioEditId) {
        List<CombatStatusVO> combatResourceFlow = getCombatResourceFlow(scenarioEditId);
        return buildCombatResourceFlowVO(combatResourceFlow);
    }

    private List<CombatStatusVO> handlerSymbol(List<CombatStatusVO> combatResourceFlow, Long libraryId) {
        if (ObjectUtil.isNull(libraryId) || CollUtils.isEmpty(combatResourceFlow)) {
            return combatResourceFlow;
        }
        List<String> platTypeList = CollUtils.mapToList(combatResourceFlow, CombatStatusVO::getPlatType);
        if (CollUtils.isEmpty(platTypeList)) {
            return combatResourceFlow;
        }

        Set<String> platTypeSet = new HashSet<>(platTypeList);
        LambdaQueryWrapper<ParaModule> queryWrapper = Wrappers.lambdaQuery(ParaModule.class)
                .in(ParaModule::getModule, platTypeSet)
                .eq(ParaModule::getLibraryId, libraryId)
                .eq(ParaModule::getIsDeleted,2);
        List<ParaModule> paraModuleList = paraModuleService.list(queryWrapper);
        if (CollUtils.isEmpty(paraModuleList)) {
            return combatResourceFlow;
        }
        Map<String, String> symbolMap = CollUtils.listToMap(paraModuleList, ParaModule::getModule, ParaModule::getSymbol);

        combatResourceFlow.forEach(item -> {
            if (symbolMap.containsKey(item.getPlatType())) {
                String symbol = symbolMap.get(item.getPlatType());
                item.setSymbol(symbol);
            }
        });
        return combatResourceFlow;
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

        // 循环获取
        for (PlatformVo platformVo : platformVoList) {
            combatStatusVO = BeanUtil.toBean(platformVo,CombatStatusVO.class);
            result.add(combatStatusVO);


            combatStatusVO.setPlatformName(platformVo.getName());
            String detailJson = ScenarioNativeUtil.getInstance().GetPlatformWithComponent(ScenarioCacheUtil.getNativeId(scenarioEditId), platformVo.getName());
            PlatformDetailVo platformDetailVo = LibResultUtil.handleObject(detailJson, PlatformDetailVo.class);
            JsonNode components = platformDetailVo.getComponents();
            combatStatusVO.setComponentList(components);
        }
        return result;
    }
}
