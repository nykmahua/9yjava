package com.vire.code.behavior.utils;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.entity.WSFScript;
import com.vire.code.base.enums.BehaviorNodeTypeEnum;
import com.vire.code.base.feign.entity.vo.BehaviorNodeLinkTree;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.DSLBlock;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.behavior.entity.model.v2.*;
import com.vire.code.behavior.entity.vo.v2.behavior.file.BehaviorScriptFileTreeVO;
import com.vire.code.behavior.entity.vo.v2.behavior.file.BehaviorScriptFileConvertVO;
import com.vire.code.behavior.entity.vo.v2.script.BehaviorNodeVO;
import com.vire.code.base.feign.entity.vo.BehaviorScriptJSONVO;
import com.vire.code.behavior.enums.v2.BehaviorParamBusinessTypeEnum;
import com.vire.code.behavior.service.v2.*;
import com.vire.code.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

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

    private final IBehaviorScriptFileService behaviorScriptFileService;

    public BehaviorScriptUtils(IBehaviorLibraryService behaviorLibraryService, INodeLibraryService nodeLibraryService, IBehaviorNodeLinkService behaviorNodeLinkService, IBehaviorParamService behaviorParamService, IBehaviorScriptFileService behaviorScriptFileService) {
        this.behaviorLibraryService = behaviorLibraryService;
        this.nodeLibraryService = nodeLibraryService;
        this.behaviorNodeLinkService = behaviorNodeLinkService;
        this.behaviorParamService = behaviorParamService;
        this.behaviorScriptFileService = behaviorScriptFileService;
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
        return buildBehaviorWSFScript0(behaviorScriptJSONVO);
    }

    private BehaviorScriptJSONVO buildScriptJSONStr(BehaviorLibrary behaviorLibrary, List<BehaviorNodeLink> behaviorNodeLinkList,List<BehaviorParam> behaviorParamList,Map<Long,List<BehaviorParam>> nodeLinkParamMap) {
        BehaviorScriptJSONVO behaviorScriptJSONVO = new BehaviorScriptJSONVO();
        behaviorScriptJSONVO.setBehaviorId(behaviorLibrary.getId());
        behaviorScriptJSONVO.setBehaviorName(behaviorLibrary.getBehaviorName());
        behaviorScriptJSONVO.setBehaviorType(behaviorLibrary.getBehaviorType());
        behaviorScriptJSONVO.setScript(behaviorLibrary.getScript());

        // 转换参数
        List<BehaviorScriptJSONVO.BehaviorVariable> variables = BeanUtil.copyToList(behaviorParamList,BehaviorScriptJSONVO.BehaviorVariable.class);
        variables.sort(Comparator.comparing(BehaviorScriptJSONVO.BehaviorVariable::getSort));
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
                variables.sort(Comparator.comparing(BehaviorScriptJSONVO.BehaviorVariable::getSort));
                linkInfo.setVariables(variableList);
            }
            result.add(linkInfo);
        }
        behaviorScriptJSONVO.setNodes(result);
        return behaviorScriptJSONVO;
    }

    private List<WSFScript> buildBehaviorWSFScript(BehaviorScriptJSONVO behaviorScriptJSONVO,List<BehaviorNodeVO> result) {
        List<BehaviorNodeVO> behaviorNodeList = new ArrayList<>(result);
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


    private List<WSFScript> buildBehaviorWSFScript0(BehaviorScriptJSONVO behaviorScriptJSONVO) {
        // 获取所有文件数据
        List<BehaviorScriptFile> behaviorScriptFiles = behaviorScriptFileService.selectListByBehaviorId(behaviorScriptJSONVO.getBehaviorId());

        // 行为脚本
        String processorScript = replaceProcessorScript(behaviorScriptJSONVO);
        Map<Long,String> nodeScriptMap = replaceNodeScript(behaviorScriptJSONVO);

        List<BehaviorScriptFileConvertVO> behaviorScriptList = new ArrayList<>();
        BehaviorScriptFileConvertVO behaviorScript;
        for (BehaviorScriptFile behaviorScriptFile : behaviorScriptFiles) {
            behaviorScript = BeanUtil.toBean(behaviorScriptFile,BehaviorScriptFileConvertVO.class);
            behaviorScriptList.add(behaviorScript);
            if (ObjectUtil.isNull(behaviorScriptFile.getBusinessId())) {
                continue;
            }
            if ("setup.txt".equals(behaviorScriptFile.getName())) {
                behaviorScript.setScript(behaviorScriptFile.getScript());
                continue;
            }
            if (BehaviorParamBusinessTypeEnum.BEHAVIOR.getBusinessType().equals(behaviorScriptFile.getBusinessType()) && "1".equals(behaviorScriptFile.getDirection())) {
                behaviorScript.setScript(processorScript);
                continue;
            }
            // 查询对应节点脚本
            if (BehaviorParamBusinessTypeEnum.NODE_LINK.getBusinessType().equals(behaviorScriptFile.getBusinessType()) && nodeScriptMap.containsKey(behaviorScriptFile.getBusinessId()) && "1".equals(behaviorScriptFile.getDirection())) {
                String nodeScript = nodeScriptMap.get(behaviorScriptFile.getBusinessId());
                behaviorScript.setScript(nodeScript);
            }
        }
        return doBuildBehaviorWSFScript(behaviorScriptList);
    }

    private Map<Long, String> replaceNodeScript(BehaviorScriptJSONVO behaviorScriptJSONVO) {
        List<BehaviorScriptJSONVO.BehaviorNodeLinkInfo> nodes = behaviorScriptJSONVO.getNodes();
        Map<Long,String> nodeScriptMap = new HashMap<>();
        for (BehaviorScriptJSONVO.BehaviorNodeLinkInfo node : nodes) {
            String script = node.getScript();
            if (StringUtils.isBlank(script)) {
                continue;
            }
            // 1.替换节点名称
            script = script.replace(BEHAVIOR_NAME_PLACEHOLDER,node.getNodeName());
            // 2.替换中文名称
            script = script.replace(BEHAVIOR_NAME_CN_PLACEHOLDER,node.getNodeNameCn());

            // 重复节点特殊处理
            if (BehaviorNodeTypeEnum.REPEATER.getCode().equals(node.getNodeType())) {
                continue;
            }

            String variables = buildVariablesBlock(node.getVariables());
            // 3.替换变量
            script = script.replace(PLACEHOLDER,variables);

            nodeScriptMap.put(node.getId(),script);
        }
        return nodeScriptMap;
    }

    private List<WSFScript> doBuildBehaviorWSFScript(List<BehaviorScriptFileConvertVO> behaviorScriptFiles) {
       if (CollUtils.isEmpty(behaviorScriptFiles)) {
           return Collections.emptyList();
       }
       // 1.先把所有节点转换为 WSFScript,并按 ID 存入 Map
        Map<Long,WSFScript> nodeMap = new HashMap<>();
        for (BehaviorScriptFileConvertVO vo : behaviorScriptFiles) {
            WSFScript target = convertSingleNode(vo);
            nodeMap.put(target.getId(),target);
        }
        List<WSFScript> rootList = new ArrayList<>();
        // 2.遍历所有节点，建立父子关系
        for (BehaviorScriptFileConvertVO vo : behaviorScriptFiles) {
            WSFScript current = nodeMap.get(vo.getId());
            Long parentId = vo.getParentId();
            // 如果根节点,直接加入根列表
            if (Long.valueOf(0L).equals(parentId)) {
                rootList.add(current);
            } else {
                // 否则，找到父节点，加入父节点的children
                WSFScript parent = nodeMap.get(parentId);
                if (parent != null) {
                    parent.getChildren().add(current);
                }
            }
        }
        // 3. 递归为所有节点设置完整路径
        for (WSFScript root : rootList) {
            setFullPathRecursively(root,root.getFileName());
        }
        return rootList;
    }

    private void setFullPathRecursively(WSFScript node, String parentFullPath) {
        node.setFullPath(parentFullPath);
        List<WSFScript> children = node.getChildren();
        if (CollUtils.isEmpty(children)) {
            return;
        }
        for (WSFScript child : node.getChildren()) {
            String childFullPath = parentFullPath + "/" + child.getFileName();
            setFullPathRecursively(child,childFullPath);
        }
    }

    private WSFScript convertSingleNode(BehaviorScriptFileConvertVO source) {
        WSFScript target = new WSFScript();
        target.setId(source.getId());
        target.setDirectory("0".equals(source.getDirection()));
        target.setFileName(source.getName());
        target.setScript(source.getScript());
        target.setSort(0);
        return target;
    }

    private String replaceProcessorScript(BehaviorScriptJSONVO behaviorScriptJSONVO) {
        return replaceProcessorScript(behaviorScriptJSONVO.getScript(),behaviorScriptJSONVO.getBehaviorName(),behaviorScriptJSONVO.getVariables(),behaviorScriptJSONVO.getNodes(),behaviorScriptJSONVO.getBehaviorId());
    }

    public String replaceProcessorScript(String script,String behaviorName,List<BehaviorScriptJSONVO.BehaviorVariable> variables,List<BehaviorScriptJSONVO.BehaviorNodeLinkInfo> nodes,Long behaviorId) {
        if (StrUtils.isBlank(script)) {
            return script;
        }

        String includeOnceScript = buildIncludeOnceScript(behaviorId);
        // 1.替换 include_once
        String replace = script.replace(PROCESSOR_INCLUDE_PLACEHOLDER,includeOnceScript);
        // 2.替换行为名称
        replace = replace.replace(PROCESSOR_NAME_PLACEHOLDER,behaviorName);
        // 3.替换参数
        String variablesScript = buildVariablesBlock(variables);
        replace = replace.replace(PROCESSOR_VARIABLES_PLACEHOLDER,variablesScript);
        // 4.替换 tree 节点
        String behaviorTree = buildAdvancedBehaviorTreeScript(nodes);
        replace = replace.replace(PROCESSOR_ADVANCED_BEHAVIOR_TREE_PLACEHOLDER,behaviorTree);

        return replace;
    }

    private String buildVariablesBlock(List<BehaviorScriptJSONVO.BehaviorVariable> behaviorParamList) {

        if (CollUtils.isEmpty(behaviorParamList)) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("script_variables\n");
        for (BehaviorScriptJSONVO.BehaviorVariable behaviorParam : behaviorParamList) {
            sb.append("      ").append(behaviorParam.getIsEditable().equals("1") ? "extern " : "")
                    .append(behaviorParam.getParamType()).append(" ")
                    .append(behaviorParam.getParamName())
                    .append(StrUtils.isNotBlank(behaviorParam.getParamValue()) ? CommonConstants.SPACE + CommonConstants.EQUALS + CommonConstants.SPACE + behaviorParam.getParamValue() + ";" : ";")
                    .append(StrUtils.isNotBlank(behaviorParam.getRemark()) ? CommonConstants.SPACE + behaviorParam.getRemark() : "")
                    .append("\n");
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

    public String buildAdvancedBehaviorTreeScript(Long behaviorId) {
        List<BehaviorNodeLink> behaviorNodeLinkList = behaviorNodeLinkService.selectListByBehaviorId(behaviorId);
        if (CollUtils.isEmpty(behaviorNodeLinkList)) {
            return "";
        }
        List<BehaviorScriptJSONVO.BehaviorNodeLinkInfo> behaviorNodeLinkInfos = BeanUtil.copyToList(behaviorNodeLinkList, BehaviorScriptJSONVO.BehaviorNodeLinkInfo.class);
        return buildAdvancedBehaviorTreeScript(behaviorNodeLinkInfos);
    }

    public String buildAdvancedBehaviorTreeScript(List<BehaviorScriptJSONVO.BehaviorNodeLinkInfo> behaviorNodeLinkInfos) {
        if (CollUtils.isEmpty(behaviorNodeLinkInfos)) {
            return "";
        }
        List<BehaviorNodeLinkTree> behaviorNodeLinkTrees = behaviorNodeLinkService.buildBehaviorNodeLinkTree(behaviorNodeLinkInfos);
        BehaviorNodeLinkTree behaviorNodeLinkTree = behaviorNodeLinkTrees.get(0);
        DSLBlock block = new DSLBlock();
        block.setName("advanced_behavior_tree");
        Stack<DSLBlock> blockStack = new Stack<>();
        blockStack.push(block);
        doBuildAdvancedBehaviorTreeScript(behaviorNodeLinkTree,blockStack);
        return block.format(0);
    }

    private void doBuildAdvancedBehaviorTreeScript(BehaviorNodeLinkTree behaviorNodeLinkTree,Stack<DSLBlock> blockStack) {
        if (ObjectUtil.isEmpty(behaviorNodeLinkTree)) {
            return;
        }
        DSLBlock parentBlock = blockStack.peek();
        // 根节点
        if (BehaviorNodeTypeEnum.ROOT.getCode().equals(behaviorNodeLinkTree.getNodeType())) {
            if (StrUtils.isNotBlank(behaviorNodeLinkTree.getNodeNameCn())){
                parentBlock.addField("name",behaviorNodeLinkTree.getNodeNameCn());
            }
            List<BehaviorNodeLinkTree> children = behaviorNodeLinkTree.getChildren();
            if (CollUtils.isNotEmpty(children)) {
                for (BehaviorNodeLinkTree child : children) {
                    doBuildAdvancedBehaviorTreeScript(child,blockStack);
                }
            }
        }

        // 逻辑节点处理
        else if (BehaviorNodeTypeEnum.isLogicalNode(behaviorNodeLinkTree.getNodeType())) {
            // 逻辑节点
            String script = BehaviorNodeTypeEnum.getScript(behaviorNodeLinkTree.getNodeType());
//            script = BehaviorNodeTypeEnum.handlerRepeaterNodeScript(script,behaviorNodeLinkTree.getNodeType(),behaviorNodeLinkTree.getVariables());
            DSLBlock logicalNodeBlock = new DSLBlock();
            parentBlock.addSubBlock(logicalNodeBlock);
            logicalNodeBlock.setName(script);
            if (StrUtils.isNotBlank(behaviorNodeLinkTree.getNodeNameCn())){
                logicalNodeBlock.addField("name",behaviorNodeLinkTree.getNodeNameCn());
            }
            blockStack.push(logicalNodeBlock);
            try {
                List<BehaviorNodeLinkTree> children = behaviorNodeLinkTree.getChildren();
                if (CollUtils.isNotEmpty(children)) {
                    for (BehaviorNodeLinkTree child : children) {
                        doBuildAdvancedBehaviorTreeScript(child,blockStack);
                    }
                }
            }finally {
                blockStack.pop();
            }
        }

        else {
            // 节点
            parentBlock.addField("behavior_node",behaviorNodeLinkTree.getNodeName());
        }
    }

    public String buildIncludeOnceScript(Long behaviorId) {
        List<BehaviorScriptFile> behaviorScriptFiles = behaviorScriptFileService.selectListByBehaviorId(behaviorId);
        Map<Long, BehaviorScriptFile> behaviorScriptFileMap = CollUtils.listToMap(behaviorScriptFiles, BehaviorScriptFile::getId);

        // 过滤出行为树节点并且是文件的数据
        List<BehaviorScriptFile> nodeLinkFileList = CollUtils.filterToList(behaviorScriptFiles, item -> item.getDirection().equals("1") && item.getBusinessType().equals(BehaviorParamBusinessTypeEnum.NODE_LINK.getBusinessType()));
        List<Long> scriptFileId = CollUtils.mapToList(nodeLinkFileList,BehaviorScriptFile::getId);
        StringBuilder sb = new StringBuilder();
        return doBuildIncludeOnceScript(scriptFileId,behaviorScriptFileMap,sb);
    }

    private String doBuildIncludeOnceScript(List<Long> scriptFileId, Map<Long, BehaviorScriptFile> behaviorScriptFileMap,StringBuilder sb) {
        for (Long id : scriptFileId) {
            List<String> nameList = new ArrayList<>();
            Long currId = id;
            // 向上遍历
            while (currId != null && currId != 0) {
                BehaviorScriptFile node = behaviorScriptFileMap.get(currId);
                if (node == null) {
                    break;
                }
                nameList.add(node.getName());
                currId = node.getParentId();
            }
            // 反转
            Collections.reverse(nameList);

            String fullPath = String.join("/",nameList);
            sb.append("include_once ").append(fullPath).append("\n");
        }
        return sb.toString();
    }
}
