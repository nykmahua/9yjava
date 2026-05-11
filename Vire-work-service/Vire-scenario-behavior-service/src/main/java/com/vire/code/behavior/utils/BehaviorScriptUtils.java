package com.vire.code.behavior.utils;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.TypeReference;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.entity.WSFScript;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.DSLBlock;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.behavior.constant.BehaviorCategoryConstant;
import com.vire.code.behavior.entity.model.v2.BehaviorLibrary;
import com.vire.code.behavior.entity.model.v2.BehaviorNodeLink;
import com.vire.code.behavior.entity.model.v2.BehaviorParam;
import com.vire.code.behavior.entity.model.v2.NodeLibrary;
import com.vire.code.behavior.entity.vo.v2.behavior.link.BehaviorNodeJSONVO;
import com.vire.code.behavior.entity.vo.v2.behavior.link.BehaviorNodeLinkTree;
import com.vire.code.behavior.entity.vo.v2.behavior.link.BehaviorNodeLinkVO;
import com.vire.code.behavior.entity.vo.v2.script.BehaviorNodeVO;
import com.vire.code.behavior.entity.vo.v2.script.BehaviorScriptJSONVO;
import com.vire.code.behavior.enums.v2.BehaviorNodeTypeEnum;
import com.vire.code.behavior.enums.v2.BehaviorParamBusinessTypeEnum;
import com.vire.code.behavior.service.v2.IBehaviorLibraryService;
import com.vire.code.behavior.service.v2.IBehaviorNodeLinkService;
import com.vire.code.behavior.service.v2.IBehaviorParamService;
import com.vire.code.behavior.service.v2.INodeLibraryService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static com.vire.code.behavior.utils.AnalysisBehaviorFileUtil.*;

/**
 * 行为脚本生成工具类
 */
@Slf4j
@Component
public class BehaviorScriptUtils {

    private final IBehaviorLibraryService behaviorLibraryService;

    private final INodeLibraryService nodeLibraryService;

    private final IBehaviorNodeLinkService behaviorNodeLinkService;

    private final IBehaviorParamService behaviorParamService;

    public BehaviorScriptUtils(IBehaviorLibraryService behaviorLibraryService, INodeLibraryService nodeLibraryService, IBehaviorNodeLinkService behaviorNodeLinkService, IBehaviorParamService behaviorParamService) {
        this.behaviorLibraryService = behaviorLibraryService;
        this.nodeLibraryService = nodeLibraryService;
        this.behaviorNodeLinkService = behaviorNodeLinkService;
        this.behaviorParamService = behaviorParamService;
    }

    public List<WSFScript> previewScript(Long behaviorId) {
        BehaviorLibrary behaviorLibrary = behaviorLibraryService.validateExist(behaviorId);
        List<BehaviorNodeLink> behaviorNodeLinkList = behaviorNodeLinkService.selectListByBehaviorId(behaviorId);
        // 行为参数
        List<BehaviorParam> behaviorParamList = behaviorParamService.selectBehaviorParamByBusinessIdAndBusinessType(behaviorLibrary.getId(), BehaviorParamBusinessTypeEnum.BEHAVIOR.getBusinessType());
        // 节点参数
        List<Long> nodeLinkIdList = CollUtils.mapToList(behaviorNodeLinkList, BehaviorNodeLink::getId);
        Map<Long, List<BehaviorParam>> nodeLinkParamMap = behaviorParamService.selectBehaviorParamByBusinessIdAndBusinessType(nodeLinkIdList, BehaviorParamBusinessTypeEnum.NODE_LINK.getBusinessType());
        // 转为 JSON 字符串
        BehaviorScriptJSONVO behaviorScriptJSONVO = buildScriptJSONStr(behaviorLibrary,behaviorNodeLinkList,behaviorParamList,nodeLinkParamMap);
        return buildBehaviorWSFScript(behaviorScriptJSONVO);
    }

    private BehaviorScriptJSONVO buildScriptJSONStr(BehaviorLibrary behaviorLibrary, List<BehaviorNodeLink> behaviorNodeLinkList,List<BehaviorParam> behaviorParamList,Map<Long,List<BehaviorParam>> nodeLinkParamMap) {
        BehaviorScriptJSONVO behaviorScriptJSONVO = new BehaviorScriptJSONVO();
        behaviorScriptJSONVO.setBehaviorName(behaviorLibrary.getBehaviorName());
        behaviorScriptJSONVO.setBehaviorType(behaviorLibrary.getBehaviorType());
        behaviorScriptJSONVO.setScript(behaviorLibrary.getScript());
        behaviorScriptJSONVO.setFullPath(behaviorLibrary.getFullPath());

        // 转换参数
        List<BehaviorScriptJSONVO.BehaviorVariable> variables = BeanUtil.copyToList(behaviorParamList,BehaviorScriptJSONVO.BehaviorVariable.class);
        behaviorScriptJSONVO.setVariables(variables);

        // 转换
        List<BehaviorScriptJSONVO.BehaviorNodeLinkInfo> result = new ArrayList<>();
        BehaviorScriptJSONVO.BehaviorNodeLinkInfo linkInfo;
        for (BehaviorNodeLink link : behaviorNodeLinkList) {
            linkInfo = new BehaviorScriptJSONVO.BehaviorNodeLinkInfo();
            BeanUtils.copyProperties(link,linkInfo);

            if (nodeLinkParamMap.containsKey(link.getId())) {
                List<BehaviorParam> behaviorParams = nodeLinkParamMap.get(link.getId());
                List<BehaviorScriptJSONVO.BehaviorVariable> variableList = BeanUtil.copyToList(behaviorParams,BehaviorScriptJSONVO.BehaviorVariable.class);
                linkInfo.setVariables(variableList);
            }
            result.add(linkInfo);
        }
        behaviorScriptJSONVO.setNodes(result);
        return behaviorScriptJSONVO;
    }

    private List<WSFScript> buildBehaviorWSFScript(BehaviorScriptJSONVO behaviorScriptJSONVO) {
        List<BehaviorNodeVO> behaviorNodeList = new ArrayList<>();
        BehaviorNodeVO behaviorNodeVO = new BehaviorNodeVO();
        behaviorNodeList.add(behaviorNodeVO);
        behaviorNodeVO.setFullPath(behaviorScriptJSONVO.getFullPath());
        // 1.替换行为节点脚本
        String replace = behaviorScriptJSONVO.getScript().replace(PROCESSOR_NAME_PLACEHOLDER, behaviorScriptJSONVO.getBehaviorName());
        // 2.替换参数
        String variablesScript = buildVariablesBlock(behaviorScriptJSONVO.getVariables());
        if (StringUtils.isNotBlank(variablesScript)) {
            replace = replace.replace(PROCESSOR_VARIABLES_PLACEHOLDER,variablesScript);
        }
        behaviorNodeVO.setScript(replace);

        // 3.替换节点变量
        List<BehaviorScriptJSONVO.BehaviorNodeLinkInfo> nodes = behaviorScriptJSONVO.getNodes();

        for (BehaviorScriptJSONVO.BehaviorNodeLinkInfo node : nodes) {
            String script = node.getScript();
            if (StringUtils.isBlank(script)) {
                continue;
            }
            behaviorNodeVO = new BehaviorNodeVO();
            behaviorNodeList.add(behaviorNodeVO);
            behaviorNodeVO.setFullPath(node.getFullPath());
            // 1.替换节点名称
            script = script.replace(BEHAVIOR_NAME_PLACEHOLDER,node.getNodeName());
            script = script.replace(BEHAVIOR_NAME_CN_PLACEHOLDER,node.getNodeNameCn());
            String variables = buildVariablesBlock(node.getVariables());
            if (StringUtils.isNotBlank(variables)) {
                script = script.replace(PLACEHOLDER,variables);
            }
            behaviorNodeVO.setScript(script);
        }

        List<WSFScript> scripts = buildTree(behaviorNodeList);


        WSFScript behaviorWSFScript = new WSFScript();
        behaviorWSFScript.setFileName("setup.txt");
        behaviorWSFScript.setDirectory(Boolean.FALSE);
        behaviorWSFScript.setScript("include_once " + behaviorScriptJSONVO.getFullPath().replace("\\","/"));
        behaviorWSFScript.setSort(1);
        scripts.add(behaviorWSFScript);
        return scripts;
    }

    private String buildVariablesBlock(List<BehaviorScriptJSONVO.BehaviorVariable> behaviorParamList) {

        if (CollUtils.isEmpty(behaviorParamList)) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("script_variables\n");
        for (BehaviorScriptJSONVO.BehaviorVariable behaviorParam : behaviorParamList) {
            sb.append("      ").append(behaviorParam.getIsEditable().equals("1") ? "extern " : "")
                    .append(behaviorParam.getParamType()).append(" ")
                    .append(behaviorParam.getParamName())
                    .append(StrUtils.isNotBlank(behaviorParam.getParamValue()) ? CommonConstants.SPACE + CommonConstants.EQUALS + CommonConstants.SPACE + behaviorParam.getParamValue() : "")
                    .append(";\n");
//            block.addField((behaviorParam.getIsEditable().equals("1") ? "extern " : " ") + behaviorParam.getParamType(),behaviorParam.getParamName() + (StrUtils.isNotBlank(behaviorParam.getParamValue()) ? CommonConstants.SPACE + CommonConstants.EQUALS + CommonConstants.SPACE + behaviorParam.getParamValue() : "") + ";");
        }
        sb.append("   end_script_variables");
        return sb.toString();
    }

    public String previewNodeScript(Long nodeId) {
        return nodeLibraryService.previewNodeScript(nodeId);
    }

    private String buildNodeScript(NodeLibrary nodeLibrary, List<BehaviorParam> behaviorParams) {
        DSLBlock block = new DSLBlock();
        block.setName("advanced_behavior " + nodeLibrary.getNodeName());
        block.addField("name",nodeLibrary.getNodeNameCn());

        if (CollUtils.isNotEmpty(behaviorParams)) {
            DSLBlock paramBlock = new DSLBlock();
            block.addSubBlock(paramBlock);
            paramBlock.setName("script_variables");
            for (BehaviorParam behaviorParam : behaviorParams) {
                paramBlock.addField(behaviorParam.getIsEditable().equals("0") ? " " : "extern " + behaviorParam.getParamType() + behaviorParam.getParamName() + (StrUtils.isNotBlank(behaviorParam.getParamValue()) ? " = " + behaviorParam.getParamValue() + ";" : ";"));
            }
        }
        block.setLastScript(nodeLibrary.getScript());
        return block.format(0);
    }

    public List<WSFScript> buildTree(List<BehaviorNodeVO> behaviorNodeList) {
        if (CollUtils.isEmpty(behaviorNodeList)) {
            return Collections.emptyList();
        }
        // 1.根节点列表
        List<WSFScript> rootList = new ArrayList<>();
        // 2.用 Map 缓存所有节点(key:节点完整路径，方便查找父节点)
        Map<String,WSFScript> nodeMap = new HashMap<>();
        AtomicInteger sequence = new AtomicInteger(1);
        for (BehaviorNodeVO entity : behaviorNodeList) {
            String fullPath = entity.getFullPath();
            String script = entity.getScript();
            // 兼容不同路径分隔符
            fullPath = fullPath.replace("\\", "/");
            if (fullPath.startsWith("/")) {
                fullPath = fullPath.substring(1);
            }
            String[] parts = fullPath.split("/");
            if (parts.length == 0) {
                continue;
            }
            StringBuilder currentPath = new StringBuilder();
            WSFScript parent = null;
            for (int i = 0; i < parts.length; i++) {
                String part = parts[i];
                if (i > 0) {
                    currentPath.append("/");
                }
                currentPath.append(part);
                String nodeKey = currentPath.toString();
                // 节点已存在，直接作为父节点，不重复创建，也不重复计数
                if (nodeMap.containsKey(nodeKey)) {
                    parent = nodeMap.get(nodeKey);
                    continue;
                }
                // 节点不存在，创建新节点，并按顺序分配sort
                boolean isFile = i == parts.length - 1;
                WSFScript node;
                int sort = sequence.getAndIncrement();
                if (isFile) {
                    // 叶子节点：文件
                    node = WSFScript.buildFile(part,script,sort);
                } else {
                    node = WSFScript.buildDir(part,sort);
                }
                nodeMap.put(nodeKey,node);
                // 挂载到父节点
                if (parent == null) {
                    rootList.add(node);
                } else {
                    parent.addChildren(node);
                }
                parent = node;
            }
        }
        sortTree(rootList);
        return rootList;
    }

    private void sortTree(List<WSFScript> rootList) {
        if (CollUtils.isEmpty(rootList)) {
            return;
        }
        rootList.sort(Comparator.comparingInt(WSFScript::getSort));
        for (WSFScript node : rootList) {
            sortTree(node.getChildren());
        }
    }

    public BehaviorLibrary getBehaviorLibrary(Long behaviorId) {
        return behaviorLibraryService.validateExist(behaviorId);
    }
}
