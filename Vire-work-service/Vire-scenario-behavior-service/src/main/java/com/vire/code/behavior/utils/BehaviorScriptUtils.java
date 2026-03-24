package com.vire.code.behavior.utils;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.TypeReference;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.DSLBlock;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.behavior.constant.BehaviorCategoryConstant;
import com.vire.code.behavior.entity.model.v2.BehaviorLibrary;
import com.vire.code.behavior.entity.model.v2.BehaviorNodeLink;
import com.vire.code.behavior.entity.model.v2.NodeLibrary;
import com.vire.code.behavior.entity.vo.v2.behavior.link.BehaviorNodeJSONVO;
import com.vire.code.behavior.entity.vo.v2.behavior.link.BehaviorNodeLinkTree;
import com.vire.code.behavior.entity.vo.v2.behavior.link.BehaviorNodeLinkVO;
import com.vire.code.behavior.entity.vo.v2.script.BehaviorScriptJSONVO;
import com.vire.code.behavior.enums.v2.BehaviorNodeTypeEnum;
import com.vire.code.behavior.service.v2.IBehaviorLibraryService;
import com.vire.code.behavior.service.v2.IBehaviorNodeLinkService;
import com.vire.code.behavior.service.v2.INodeLibraryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 行为脚本生成工具类
 */
@Slf4j
@Component
public class BehaviorScriptUtils {

    private final IBehaviorLibraryService behaviorLibraryService;

    private final INodeLibraryService nodeLibraryService;

    private final IBehaviorNodeLinkService behaviorNodeLinkService;

    public BehaviorScriptUtils(IBehaviorLibraryService behaviorLibraryService, INodeLibraryService nodeLibraryService, IBehaviorNodeLinkService behaviorNodeLinkService) {
        this.behaviorLibraryService = behaviorLibraryService;
        this.nodeLibraryService = nodeLibraryService;
        this.behaviorNodeLinkService = behaviorNodeLinkService;
    }

    public String previewScript(Long behaviorId) {
        BehaviorLibrary behaviorLibrary = behaviorLibraryService.validateExist(behaviorId);
        List<BehaviorNodeLink> behaviorNodeLinkList = behaviorNodeLinkService.selectListByBehaviorId(behaviorId);
        // 转为 JSON 字符串
        String json = buildScriptJSONStr(behaviorLibrary,behaviorNodeLinkList);
        return buildBehaviorScript(json);
    }

    private String buildScriptJSONStr(BehaviorLibrary behaviorLibrary, List<BehaviorNodeLink> behaviorNodeLinkList) {
        BehaviorScriptJSONVO behaviorScriptJSONVO = new BehaviorScriptJSONVO();
        behaviorScriptJSONVO.setBehaviorName(behaviorLibrary.getBehaviorName());
        behaviorScriptJSONVO.setBehaviorType(behaviorLibrary.getBehaviorType());
        behaviorScriptJSONVO.setOtherScript(behaviorLibrary.getOtherScript());

        // 转换参数
        List<BehaviorScriptJSONVO.BehaviorVariable> variables = convertVariables(behaviorLibrary.getVariables());
        behaviorScriptJSONVO.setVariables(variables);

        // 转换
        List<BehaviorScriptJSONVO.BehaviorNodeLinkInfo> result = new ArrayList<>();
        BehaviorScriptJSONVO.BehaviorNodeLinkInfo linkInfo;
        for (BehaviorNodeLink link : behaviorNodeLinkList) {
            linkInfo = new BehaviorScriptJSONVO.BehaviorNodeLinkInfo();
            BeanUtils.copyProperties(link,linkInfo);
            List<BehaviorScriptJSONVO.BehaviorVariable> variableList = convertVariables(link.getVariables());
            linkInfo.setVariables(variableList);
            result.add(linkInfo);
        }
        behaviorScriptJSONVO.setNodes(result);
        return JSONObject.toJSONString(behaviorScriptJSONVO);
    }

    private List<BehaviorScriptJSONVO.BehaviorVariable> convertVariables(String variables) {
        if (StrUtils.isNotBlank(variables)) {
            return JSONObject.parseObject(variables, new TypeReference<List<BehaviorScriptJSONVO.BehaviorVariable>>() {
            });
        }
        return Collections.emptyList();
    }

    private String buildBehaviorScript(String json) {
        BehaviorScriptJSONVO behaviorScriptJSONVO = JSONObject.parseObject(json, BehaviorScriptJSONVO.class);
        List<BehaviorScriptJSONVO.BehaviorNodeLinkInfo> nodes = behaviorScriptJSONVO.getNodes();

        List<DSLBlock> nodeBlockList = new ArrayList<>();
        DSLBlock block = new DSLBlock();
        block.setName("processor " + behaviorScriptJSONVO.getBehaviorName() + CommonConstants.SPACE + behaviorScriptJSONVO.getBehaviorType());

        if (CollUtils.isNotEmpty(nodes)) {
            List<BehaviorNodeLinkTree> behaviorNodeLinkTreeList = behaviorNodeLinkService.buildBehaviorNodeLinkTree(nodes);
            // 只会存在一个根节点
            BehaviorNodeLinkTree behaviorNodeLinkTree = behaviorNodeLinkTreeList.get(0);
            doBuildBehaviorScript(behaviorNodeLinkTree,block,nodeBlockList);
        } else {
            DSLBlock treeBlock = new DSLBlock();
            treeBlock.setName("advanced_behavior_tree");
            block.addSubBlock(treeBlock);
        }

        nodeBlockList.add(block);
        StringBuilder sb = new StringBuilder();
        for (DSLBlock b : nodeBlockList) {
            sb.append(b.format(0)).append(System.lineSeparator());
        }
        return sb.toString();
    }

//    private String buildBehaviorScript(BehaviorLibrary behaviorLibrary,List<BehaviorNodeLink> behaviorNodeLinkList) {
//        List<DSLBlock> nodeBlockList = new ArrayList<>();
//        DSLBlock block = new DSLBlock();
//        block.setName("processor " + behaviorLibrary.getBehaviorName() + CommonConstants.SPACE + behaviorLibrary.getBehaviorType());
//
//        if (CollUtils.isNotEmpty(behaviorNodeLinkList)) {
//            List<BehaviorNodeLinkTree> behaviorNodeLinkTreeList = behaviorNodeLinkService.buildBehaviorNodeLinkTree(behaviorNodeLinkList);
//            // 只会存在一个根节点
//            BehaviorNodeLinkTree behaviorNodeLinkTree = behaviorNodeLinkTreeList.get(0);
//            doBuildBehaviorScript(behaviorNodeLinkTree,block,nodeBlockList);
//        } else {
//            DSLBlock treeBlock = new DSLBlock();
//            treeBlock.setName("advanced_behavior_tree");
//            block.addSubBlock(treeBlock);
//        }
//
//        nodeBlockList.add(block);
//        StringBuilder sb = new StringBuilder();
//        for (DSLBlock b : nodeBlockList) {
//            sb.append(b.format(0)).append(System.lineSeparator());
//        }
//        return sb.toString();
//    }

    private void doBuildBehaviorScript(BehaviorNodeLinkTree behaviorNodeLinkTree, DSLBlock block, List<DSLBlock> nodeBlockList) {
        DSLBlock paramBlock = block;
        if (BehaviorNodeTypeEnum.ROOT.getCode().equals(behaviorNodeLinkTree.getNodeType())) {
            if (StrUtils.isNotBlank(behaviorNodeLinkTree.getExtraScript())) {
                block.addField(behaviorNodeLinkTree.getExtraScript());
            }
            DSLBlock treeBlock = new DSLBlock();
            treeBlock.setName(BehaviorCategoryConstant.ADVANCED_BEHAVIOR_TREE);
            paramBlock.addSubBlock(treeBlock);
            paramBlock = treeBlock;
        } else if (BehaviorNodeTypeEnum.isLogicalNode(behaviorNodeLinkTree.getNodeType())) {
            String script = BehaviorNodeTypeEnum.getScript(behaviorNodeLinkTree.getNodeType());
            DSLBlock logicalNodeBlock = new DSLBlock();
            logicalNodeBlock.setName(script);
            block.addSubBlock(logicalNodeBlock);
            paramBlock = logicalNodeBlock;
        } else if (BehaviorNodeTypeEnum.isNode(behaviorNodeLinkTree.getNodeType())) {
            block.addField("behavior_node" + CommonConstants.SPACE + behaviorNodeLinkTree.getNodeName());
            buildBehaviorNodeBlock(behaviorNodeLinkTree,nodeBlockList);
        }

        List<BehaviorNodeLinkTree> children = behaviorNodeLinkTree.getChildren();
        if (CollUtils.isEmpty(children)) {
            return;
        }
        for (BehaviorNodeLinkTree child : children) {
            doBuildBehaviorScript(child,paramBlock,nodeBlockList);
        }
    }

    private void buildBehaviorNodeBlock(BehaviorNodeLinkTree behaviorNodeLinkTree, List<DSLBlock> nodeBlockList) {
        DSLBlock nodeBlock = new DSLBlock();
        nodeBlockList.add(nodeBlock);
        nodeBlock.setName(BehaviorCategoryConstant.ADVANCED_BEHAVIOR + CommonConstants.SPACE + behaviorNodeLinkTree.getNodeName());

        if (StrUtils.isNotBlank(behaviorNodeLinkTree.getNodeNameCn())) {
            nodeBlock.addField("name",behaviorNodeLinkTree.getNodeNameCn());
        }
        if (StrUtils.isNotBlank(behaviorNodeLinkTree.getVariables())) {
            DSLBlock block = buildVariablesBlock(behaviorNodeLinkTree.getVariables());
            nodeBlock.addSubBlock(block);
        }
    }

    private DSLBlock buildVariablesBlock(String variables) {
        DSLBlock block = new DSLBlock();
        if (StrUtils.isBlank(variables)) {
            return block;
        }
        block.setName(BehaviorCategoryConstant.SCRIPT_VARIABLES);
        JSONArray jsonArray = JSONArray.parseArray(variables);
        for (Object o : jsonArray) {
            JSONObject jsonObject = (JSONObject) o;
            String type = jsonObject.get("type").toString();
            String declaration = jsonObject.get("declaration").toString();
            String value = jsonObject.get("value").toString();
            block.addField(type,declaration + (StrUtils.isNotBlank(value) ? CommonConstants.SPACE + CommonConstants.EQUALS + CommonConstants.SPACE + value : "") + ";");
        }
        return block;
    }

    public String previewNodeScript(Long nodeId) {
        NodeLibrary nodeLibrary = nodeLibraryService.validateExist(nodeId);
        return nodeLibrary.getScript();
    }
}
