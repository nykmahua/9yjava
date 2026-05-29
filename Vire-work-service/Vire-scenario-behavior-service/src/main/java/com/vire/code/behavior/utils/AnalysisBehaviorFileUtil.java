package com.vire.code.behavior.utils;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.vire.code.base.enums.BehaviorRepeaterNodeTypeEnum;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.PathUtil;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.base.utils.ZipUtil;
import com.vire.code.behavior.constant.BehaviorCategoryConstant;
import com.vire.code.behavior.entity.form.v2.behavior.library.BehaviorLibraryEditRequest;
import com.vire.code.behavior.entity.form.v2.behavior.library.BehaviorLibrarySaveRequest;
import com.vire.code.behavior.entity.form.v2.behavior.link.BehaviorNodeLinkSaveRequest;
import com.vire.code.behavior.entity.model.v2.BehaviorLibrary;
import com.vire.code.behavior.entity.model.v2.BehaviorParam;
import com.vire.code.behavior.entity.model.v2.BehaviorScriptFile;
import com.vire.code.base.feign.entity.vo.BehaviorNodeLinkInfoVO;
import com.vire.code.base.enums.BehaviorNodeTypeEnum;
import com.vire.code.behavior.enums.v2.BehaviorParamBusinessTypeEnum;
import com.vire.code.behavior.service.v2.IBehaviorLibraryService;
import com.vire.code.behavior.service.v2.IBehaviorNodeLinkService;
import com.vire.code.behavior.service.v2.IBehaviorParamService;
import com.vire.code.behavior.service.v2.IBehaviorScriptFileService;
import com.vire.code.exception.ServiceException;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 解析行为工具类
 */
@Slf4j
@Component
public class AnalysisBehaviorFileUtil {

    public static final String SET_UP = "setup.txt";

    private static final String SCRIPT_VARIABLES = "script_variables";

    private static final String END_SCRIPT_VARIABLES = "end_" + SCRIPT_VARIABLES;

    private static final String ADVANCED_BEHAVIOR_TREE = "advanced_behavior_tree";

    private static final String END_ADVANCED_BEHAVIOR_TREE = "end_" + ADVANCED_BEHAVIOR_TREE;

    /** include_once 正则 */
    private static final Pattern INCLUDE_ONCE_PATTERN = Pattern.compile("^\\s*include(?:_once)?\\s+((?:.*/)?([^/]+))\\S*$");

    private static final Pattern SCRIPT_VARS_PATTERN = Pattern.compile("(?s)script_variables\\s*(.*?)\\s*end_script_variables");

    /** 变量正则 */
//    private static final Pattern VARIABLES_PATTERN = Pattern.compile("^\\s*(extern\\s+)?(\\w+)\\s+(\\w+)\\s*=?\\s*(.*?);?\\s*(#.*)?$");
    private static final Pattern VARIABLES_PATTERN = Pattern.compile("^\\s*(extern\\s+)?([\\w<>,\\s]+)\\s+(\\w+)\\s*=?\\s*(.*?);\\s*(#.*)?$");

    private static final Pattern LABEL_PATTERN = Pattern.compile("#label\\s+(.*?)(?=#|$)");

    private static final Pattern UNIT_PATTERN = Pattern.compile("#unit\\s+(.*?)(?=#|$)");

    private static final Pattern MIN_PATTERN = Pattern.compile("#min\\s+(.*?)(?=#|$)");

    private static final Pattern MAX_PATTERN = Pattern.compile("#max\\s+(.*?)(?=#|$)");

    /** 获取处理器内部脚本正则 */
    private static final Pattern PROCESSOR_INNER_PATTERN = Pattern.compile("(?s)^\\s*processor\\s+[\\w_]+\\s+[\\w_]+\\s*([\\s\\S]*?)^\\s*end_processor\\s*$",Pattern.MULTILINE);

    private static final Pattern ADVANCED_BEHAVIOR_TREE_PATTERN = Pattern.compile("(?s)(?m)^\\s*advanced_behavior_tree\\s*([\\s\\S]*?)^\\s*end_advanced_behavior_tree\\s*$");

    /** processor 正则 */
    private static final Pattern PROCESSOR_PATTERN0 = Pattern.compile("(?m)^\\s*processor\\s+([a-zA-Z0-9_]+)\\s+([a-zA-Z0-9_]+)");
    private static final Pattern PROCESSOR_PATTERN = Pattern.compile("(?m)^\\s*processor\\s+(\\S+)\\s+(\\S+)\\s*$");

    /** 节点正则,用于匹配整个块 */
    private static final Pattern ADVANCED_BEHAVIOR_PATTERN = Pattern.compile("advanced_behavior\\s+(\\w+)(.*?)end_advanced_behavior",Pattern.DOTALL | Pattern.MULTILINE);
    /** 用于匹配 advanced_behavior 后的名称 */
    private static final Pattern BEHAVIOR_PATTERN = Pattern.compile("^(\\s*advanced_behavior\\s+)(\\S+)(.*)$");

    /** 节点名称正则 */
    private static final Pattern NAME_PATTERN = Pattern.compile("^\\s*name\\s+([^#\\n]+)",Pattern.MULTILINE);

    private static final String ADVANCED_BEHAVIOR_TREE_PLACEHOLDER_REGEX = "(?s)([\\t]*)advanced_behavior_tree.*?\\1end_advanced_behavior_tree";

    private static final Pattern ADVANCED_BEHAVIOR_NAME_PATTERN = Pattern.compile("advanced_behavior\\s+([\\w-]+)");

    public static final String VAR_BLOCK_REGEX = "(?s)script_variables.*?end_script_variables";

    public static final String INCLUDE_REGEX = "(?m)(^include_once.*\\R?)+";
//    public static final String INCLUDE_REGEX = "(?m)^(\\s*)include_once.*";

    public static final String PLACEHOLDER = "{{SCRIPT_VARS_PLACEHOLDER}}";

    /** 节点名称占位符 */
    public static final String BEHAVIOR_NAME_PLACEHOLDER = "{{BEHAVIOR_NAME_PLACEHOLDER}}";
    /** 节点名称占位符(中文) */
    public static final String BEHAVIOR_NAME_CN_PLACEHOLDER = "{{BEHAVIOR_NAME_CN_PLACEHOLDER}}";

    public static final String PROCESSOR_NAME_PLACEHOLDER = "{{PROCESSOR_NAME_PLACEHOLDER}}";

    public static final String PROCESSOR_VARIABLES_PLACEHOLDER = "{{PROCESSOR_VARIABLES_PLACEHOLDER}}";

    public static final String PROCESSOR_INCLUDE_PLACEHOLDER = "{{PROCESSOR_INCLUDE_PLACEHOLDER}}";

    public static final String PROCESSOR_ADVANCED_BEHAVIOR_TREE_PLACEHOLDER = "{{ADVANCED_BEHAVIOR_TREE_PLACEHOLDER}}";

    private final IBehaviorLibraryService behaviorLibraryService;

    private final IBehaviorNodeLinkService behaviorNodeLinkService;

    private final IBehaviorScriptFileService behaviorScriptFileService;

    private final IBehaviorParamService behaviorParamService;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BehaviorScript {
        /** 英文名 */
        private String englishName;
        /** 中文名 */
        private String chineseName;
        /** 变量 */
        private List<BehaviorParam> variables;
        /** 脚本所有内容 */
        private String content;
        /** 节点类型 */
        private Integer nodeType;
        /** 完整路径 */
        private String fullPath;
        /** 子集 */
        private List<BehaviorScript> children = new ArrayList<>();

        public void addChildren(BehaviorScript behaviorScript) {
            children.add(behaviorScript);
        }
    }

    @Data
    public static class NodeLibraryEditScript {
        private String content;
        private List<BehaviorParam> variables;
    }

    @Data
    public static class IncludeScript {

        @ApiModelProperty(value = "脚本")
        private String content;

        @ApiModelProperty(value = "完整路径")
        private String fullPath;
    }

    public AnalysisBehaviorFileUtil(IBehaviorLibraryService behaviorLibraryService, IBehaviorNodeLinkService behaviorNodeLinkService, IBehaviorScriptFileService behaviorScriptFileService, IBehaviorParamService behaviorParamService) {
        this.behaviorLibraryService = behaviorLibraryService;
        this.behaviorNodeLinkService = behaviorNodeLinkService;
        this.behaviorScriptFileService = behaviorScriptFileService;
        this.behaviorParamService = behaviorParamService;
    }


    public void analysisFile(MultipartFile file,Long groupId) throws Exception {
        // 1.解压文件
        Path rootPath = unzip(file);
        // 2.校验文件是否存在
        rootPath = validateSetupTxtExist(rootPath);
        // 3.提取所有 include
        Path setupPath = rootPath.resolve(SET_UP);
        rootPath = rootPath.toRealPath();
        List<String> lines = readTxtContent(setupPath);
        List<Path> processorPaths = extractProcessorPathFromSetup(setupPath,lines);
        // 4.逐个解析每个 processor
        for (int i = 0; i < processorPaths.size(); i++) {
            String setupContent = lines.get(i);
            Path processorPath = processorPaths.get(i).toRealPath();
            parseProcessor(processorPath,rootPath,setupContent,groupId);
        }
    }

    private void parseProcessor(Path processorPath,Path rootPath,String setupFileContent,Long groupId) throws Exception {
        String scriptContent = readTxtContentString(processorPath);
        // 收集 include_once 映射
        List<IncludeScript> normalScript = new ArrayList<>();
        Map<String,IncludeScript> includeMap = collectIncludeMap(processorPath,rootPath,scriptContent,normalScript);
        // 提取 processor 名称
        String processorName = extractProcessorName(scriptContent);
        // 解析变量
        List<BehaviorParam> behaviorParams = parseVariables(scriptContent);
        // 替换占位符
        scriptContent = scriptContent.replaceAll(INCLUDE_REGEX,PROCESSOR_INCLUDE_PLACEHOLDER);
        scriptContent = replaceBehaviorScript(scriptContent,processorName);
        // 保存主表
        Long behaviorId = saveBehaviorLibrary(groupId, processorName, "behavior",behaviorParams,scriptContent,rootPath.relativize(processorPath).toString());
        behaviorScriptFileService.create(rootPath.relativize(processorPath).toString(),behaviorId,behaviorId, BehaviorParamBusinessTypeEnum.BEHAVIOR.getBusinessType(),null);
        behaviorScriptFileService.create("setup.txt",behaviorId,behaviorId,BehaviorParamBusinessTypeEnum.BEHAVIOR.getBusinessType(),setupFileContent);
        // 处理普通脚本
        handlerNormalScript(behaviorId,normalScript);
        if (ObjectUtil.isNull(behaviorId)) {
            return;
        }
        // 解析节点
        parseBehaviorTree(includeMap,scriptContent,behaviorId,rootPath);
    }

    private void handlerNormalScript(Long behaviorId, List<IncludeScript> normalScript) {
        if (CollUtils.isEmpty(normalScript)) {
            return;
        }
        for (IncludeScript includeScript : normalScript) {
            behaviorScriptFileService.create(includeScript.getFullPath(),behaviorId,behaviorId,BehaviorParamBusinessTypeEnum.NORMAL_SCRIPT.getBusinessType(), includeScript.getContent());
        }
    }


    private String replaceBehaviorScript(String scriptContent, String processorName) {
        scriptContent = scriptContent.replaceFirst(Pattern.quote("processor " + processorName),"processor " + PROCESSOR_NAME_PLACEHOLDER);
        return scriptContent.replaceAll(VAR_BLOCK_REGEX, PROCESSOR_VARIABLES_PLACEHOLDER);
    }

    private Map<String, IncludeScript> collectIncludeMap(Path processorPath,Path rootPath,String scriptContent,List<IncludeScript> normalScript) throws IOException {
        Map<String,IncludeScript> includeMap = new HashMap<>();
        log.info("导入行为rootPath:{}",rootPath);
        for (String line : scriptContent.split("\n")) {
            String trimLine = line.trim();
            if (trimLine.isEmpty()) continue;

            Matcher matcher = INCLUDE_ONCE_PATTERN.matcher(trimLine);
            if (matcher.find()) {
                String fullPath = matcher.group(1);
                Path path = PathUtil.joinPath(rootPath,processorPath,fullPath);
                fullPath = rootPath.relativize(path).toString();
                String content = readTxtContentString(path);
                Matcher nameMatcher = ADVANCED_BEHAVIOR_NAME_PATTERN.matcher(content);
                if (nameMatcher.find()) {
                    String name = nameMatcher.group(1);
                    IncludeScript includeScript = new IncludeScript();
                    includeScript.setContent(content);
                    includeScript.setFullPath(fullPath);
                    includeMap.put(name,includeScript);
                } else {
                    // 认为是普通脚本（脚本或变量）
                    IncludeScript includeScript = new IncludeScript();
                    includeScript.setFullPath(fullPath);
                    includeScript.setContent(content);
                    normalScript.add(includeScript);
                }
            }
        }
        return includeMap;
    }

    private Path handlerNodePath(Path processorPath, String fullPath) {
        fullPath = fullPath.replace("\\","/");
        String[] split = fullPath.split("/");

        // 上级目录
        if (split[0].equals("..")) {
            String nodePath = fullPath.substring(2);
            Path parent = processorPath.getParent().getParent();
            return Paths.get(parent.toAbsolutePath().toString(),nodePath);
        }
        // 当前目录
        else if (split[0].equals(".")) {
            String nodePath = fullPath.substring(1);
            Path parent = processorPath.getParent();
            return Paths.get(parent.toAbsolutePath().toString(),nodePath);
        }
        throw new ServiceException("未找到路径,请检查代码");
    }

    private boolean hasDirectory(String pathStr) {
        if (StrUtils.isBlank(pathStr)) {
            return false;
        }
        Path path = Paths.get(pathStr);
        return path.getParent() != null;
    }

//    private Long initDefaultRoot(Long behaviorId,String name, String varJSON, String otherScript) {
//        return saveBehaviorNodeLink(behaviorId,"ROOT",name,BehaviorNodeTypeEnum.ROOT.getCode(), 0L,otherScript,varJSON,1);
//    }
//
//    private Long saveBehaviorNodeLink(Long behaviorId,String nodeName,String nodeNameCn,Integer nodeType,Long parentId,String script,String variables,Integer sort) {
//        BehaviorNodeLinkSaveRequest saveRequest = new BehaviorNodeLinkSaveRequest();
//        saveRequest.setBehaviorId(behaviorId);
//        saveRequest.setVariables(variables);
//        saveRequest.setScript(script);
//        saveRequest.setNodeName(nodeName);
//        saveRequest.setNodeNameCn(nodeNameCn);
//        saveRequest.setNodeType(nodeType);
//        saveRequest.setParentId(parentId);
//        saveRequest.setSort(sort);
//        return behaviorNodeLinkService.create(saveRequest);
//    }

    private String collectAttrLines(String scriptContent) {
        Matcher matcher = PROCESSOR_INNER_PATTERN.matcher(scriptContent);
        if (!matcher.find()) {
            throw new ServiceException("解析 processor 脚本失败");
        }
        String script = matcher.group(1);
        List<String> lines = new ArrayList<>();
        boolean inVariables = false;
        boolean inTree = false;
        for (String line : script.split("\n")) {
            String trim = line.trim();
            if (trim.isEmpty()) continue;

            if (trim.startsWith(SCRIPT_VARIABLES)) {
                inVariables = true;
                continue;
            }
            if (trim.startsWith(END_SCRIPT_VARIABLES)) {
                inVariables = false;
                continue;
            }
            if (trim.startsWith(ADVANCED_BEHAVIOR_TREE)) {
                inTree = true;
                continue;
            }
            if (trim.startsWith(END_ADVANCED_BEHAVIOR_TREE)) {
                inTree = false;
                continue;
            }
            if (inVariables || inTree) {
                continue;
            }
            lines.add(trim);
        }
        if (CollUtils.isEmpty(lines)) {
            return null;
        }
        return StrUtils.join("\n",lines);
    }

    private void parseBehaviorTree(Map<String,IncludeScript> includeMap,String scriptContent, Long behaviorId,Path rootPath) throws Exception {
        Matcher matcher = ADVANCED_BEHAVIOR_TREE_PATTERN.matcher(scriptContent);
        if (!matcher.find()) {
            return;
        }
        updateBehaviorLibraryScript(behaviorId,scriptContent);

        String script = matcher.group(0);
        BehaviorScript behaviorScript = doParseBehaviorTree(script);
        createBehaviorNodeLinkList(behaviorScript,includeMap,behaviorId,0L,new AtomicInteger(1),rootPath);
    }

    private void updateBehaviorLibraryScript(Long behaviorId, String scriptContent) {
        scriptContent = scriptContent.replaceAll(ADVANCED_BEHAVIOR_TREE_PLACEHOLDER_REGEX,PROCESSOR_ADVANCED_BEHAVIOR_TREE_PLACEHOLDER);
        BehaviorLibrary behaviorLibrary = new BehaviorLibrary();
        behaviorLibrary.setId(behaviorId);
        behaviorLibrary.setScript(scriptContent);
        behaviorLibraryService.updateById(behaviorLibrary);
    }

    private void createBehaviorNodeLinkList(BehaviorScript behaviorScript, Map<String, IncludeScript> includeMap, Long behaviorId,Long parentId,AtomicInteger sort,Path rootPath) throws Exception {
        BehaviorNodeLinkSaveRequest request = getBehaviorNodeLinkSaveRequest(behaviorScript, behaviorId,parentId, sort);
        handlerScript(request,includeMap);
        Long behaviorParentId = behaviorNodeLinkService.createBehaviorNodeLink(request);
        behaviorScriptFileService.create(request.getFullPath(),behaviorId,behaviorParentId,BehaviorParamBusinessTypeEnum.NODE_LINK.getBusinessType(),null);

        List<BehaviorScript> children = behaviorScript.getChildren();
        for (BehaviorScript child : children) {
            createBehaviorNodeLinkList(child,includeMap,behaviorId,behaviorParentId,sort,rootPath);
        }
    }

    private static @NotNull BehaviorNodeLinkSaveRequest getBehaviorNodeLinkSaveRequest(BehaviorScript behaviorScript, Long behaviorId,Long parentId, AtomicInteger sort) {
        BehaviorNodeLinkSaveRequest request = new BehaviorNodeLinkSaveRequest();
        request.setBehaviorId(behaviorId);
        request.setNodeName(behaviorScript.getEnglishName());
        request.setNodeNameCn(behaviorScript.getChineseName());
        request.setParentId(parentId);
        request.setSort(sort.getAndIncrement());
        request.setVariables(behaviorScript.getVariables());
        request.setNodeType(behaviorScript.getNodeType());
        request.setScript(behaviorScript.getContent());
        return request;
    }

    private void handlerScript(BehaviorNodeLinkSaveRequest request, Map<String, IncludeScript> includeMap){
        if (!BehaviorNodeTypeEnum.NODE.getCode().equals(request.getNodeType())) {
            return;
        }
        String nodeName = request.getNodeName();
        if (!includeMap.containsKey(nodeName)) {
            throw new ServiceException("引用节点不存在");
        }
        IncludeScript includeScript = includeMap.get(nodeName);
        BehaviorScript behaviorScript = parseBehaviorNode(includeScript.getContent());

        request.setNodeNameCn(behaviorScript.getChineseName());
        request.setVariables(behaviorScript.getVariables());
        request.setScript(behaviorScript.getContent());
        request.setFullPath(includeScript.getFullPath());
    }

    private BehaviorScript doParseBehaviorTree(String script) {
        String[] lines = script.split("\n");
        Deque<BehaviorScript> stack = new ArrayDeque<>();
        BehaviorScript root = null;
        BehaviorScript current = new BehaviorScript();
        for (String line : lines) {
            String trimLine = line.trim();
            if (trimLine.isEmpty()) {
                continue;
            }

            // 1.进入 advanced_behavior_tree 块
            if (trimLine.equals(BehaviorCategoryConstant.ADVANCED_BEHAVIOR_TREE)) {
                root = new BehaviorScript();
                root.setEnglishName("ROOT");
                root.setNodeType(BehaviorNodeTypeEnum.ROOT.getCode());
                current = root;
                stack.push(current);
                continue;
            }

            // 2.离开 advanced_behavior_tree
            if (trimLine.equals(BehaviorCategoryConstant.END_ADVANCED_BEHAVIOR_TREE)) {
                break;
            }

            // 重复节点
            if (trimLine.startsWith(BehaviorCategoryConstant.SPECIAL_CONTROL_NODE)) {
                int index = trimLine.indexOf(BehaviorCategoryConstant.SPECIAL_CONTROL_NODE);
                String content = trimLine.substring(index + BehaviorCategoryConstant.SPECIAL_CONTROL_NODE.length());
                List<BehaviorParam> behaviorParams = buildRepeaterVariables(content);
                BehaviorScript child = new BehaviorScript();
                child.setNodeType(BehaviorNodeTypeEnum.REPEATER.getCode());
                child.setEnglishName(BehaviorCategoryConstant.SPECIAL_CONTROL_NODE);
                child.setChineseName(BehaviorNodeTypeEnum.getInfo(child.getNodeType()));
                child.setVariables(behaviorParams);
                current.addChildren(child);
                current = child;
                stack.push(current);
                continue;
            } else if (trimLine.matches(BehaviorCategoryConstant.CONTROL_NODE)) {
                BehaviorScript child = new BehaviorScript();
                child.setNodeType(BehaviorNodeTypeEnum.getCode(trimLine));
                child.setEnglishName(trimLine);
                child.setChineseName(BehaviorNodeTypeEnum.getInfo(child.getNodeType()));
                current.addChildren(child);
                current = child;
                stack.push(current);
                continue;
            }

            // 4.控制节点结束
            if (trimLine.startsWith(BehaviorCategoryConstant.END)) {
                if (!stack.isEmpty()) {
                    stack.pop();
                    BehaviorScript peek = stack.peek();
                    if (ObjectUtil.isNotNull(peek)) {
                        current = peek;
                    }

                }
                continue;
            }

            // 5.name 行
            if (trimLine.startsWith("name")) {
                current.setChineseName(trimLine.substring(5).trim());
                continue;
            }

            // 6.behavior_node
            if (trimLine.startsWith(BehaviorCategoryConstant.BEHAVIOR_NODE)) {
                BehaviorScript behavior = new BehaviorScript();
                String name = trimLine.split("\\s+")[1];
                behavior.setEnglishName(name);
                behavior.setNodeType(BehaviorNodeTypeEnum.NODE.getCode());
                current.addChildren(behavior);
                continue;
            }
            BehaviorScript peek = stack.peek();
            if (ObjectUtil.isNotNull(peek)) {
                peek.setContent((StrUtils.isNotBlank(peek.getContent()) ? peek.getContent() + "\n" : "") + line);
            }
        }
        return root;
    }

    private List<BehaviorParam> buildRepeaterVariables(String content) {
        if (StrUtils.isBlank(content.trim())) {
            throw new ServiceException("重复节点脚本异常");
        }
        String[] split = content.trim().split(" ");

        int sort = 1;
        List<BehaviorParam> result = new ArrayList<>();
        String repeaterType = BehaviorRepeaterNodeTypeEnum.compareScriptGetCode(split[0]);
        BehaviorParam behaviorParam = new BehaviorParam();
        behaviorParam.setIsEditable("0");
        behaviorParam.setParamName("repeater_type");
        behaviorParam.setParamValue(repeaterType);
        behaviorParam.setSort(sort++);
        result.add(behaviorParam);

        // 按次数重复获取 split[1]
        if (BehaviorRepeaterNodeTypeEnum.NUMBER_REPEAT.getCode().equals(repeaterType) || BehaviorRepeaterNodeTypeEnum.TIME_REPEAT.getCode().equals(repeaterType)) {
            behaviorParam = new BehaviorParam();
            behaviorParam.setIsEditable("0");
            behaviorParam.setParamName("repeater_value");
            behaviorParam.setParamValue(split[1]);
            behaviorParam.setSort(sort++);
            result.add(behaviorParam);
        }

        // 按时间重复获取 split[2]
        if (BehaviorRepeaterNodeTypeEnum.TIME_REPEAT.getCode().equals(repeaterType)) {
            behaviorParam = new BehaviorParam();
            behaviorParam.setIsEditable("0");
            behaviorParam.setParamName("repeater_unit");
            behaviorParam.setParamValue(split[2]);
            behaviorParam.setSort(sort);
            result.add(behaviorParam);
        }

        return result;
    }


    /**
     * 解析节点信息
     * @param content 节点路径
     * @return 节点信息
     */
    public BehaviorScript parseBehaviorNode4(String content) throws Exception {

        Matcher matcher = ADVANCED_BEHAVIOR_PATTERN.matcher(content);
        BehaviorScript behaviorScript = new BehaviorScript();
        if (!matcher.find()) {
            behaviorScript.setContent(content);
           return behaviorScript;
        }
        // 1.获取英文名
        String name = matcher.group(1);
        behaviorScript.setEnglishName(name);

        // 2.整个块内容
        String nodeContent = parseBehaviorNodeContent(content);
        behaviorScript.setContent(nodeContent);
        // 3.中文名
        Matcher nameMatcher = NAME_PATTERN.matcher(content);
        if (nameMatcher.find()) {
            behaviorScript.setChineseName(nameMatcher.group(1).trim());
        }
        // 4.解析变量
        List<BehaviorParam> behaviorParams = parseVariables(content);
        behaviorScript.setVariables(behaviorParams);
        return behaviorScript;
    }


    public NodeLibraryEditScript parseBehaviorNode0(String content) throws Exception {
        NodeLibraryEditScript script = new NodeLibraryEditScript();
        List<BehaviorParam> behaviorParams = parseVariables(content);
        script.setVariables(behaviorParams);

        String replaceContent = content.replaceAll(VAR_BLOCK_REGEX, PLACEHOLDER);
        script.setContent(replaceContent);
        return script;
    }

    /**
     * 导入节点解析方法（判断 advanced_behavior，如没有该标签，直接抛错）
     * @param content 脚本内容
     * @return 解析数据
     */
    public BehaviorScript parseBehaviorNode(String content){
        Matcher matcher = ADVANCED_BEHAVIOR_PATTERN.matcher(content);
        BehaviorScript behaviorScript = new BehaviorScript();
        if (!matcher.find()) {
            throw new ServiceException("节点脚本错误");
        }
        // 1.获取英文名
        String name = matcher.group(1);
        // 标签内的内容
        String innerContent = matcher.group(2);
        behaviorScript.setEnglishName(name);

        // 改为占位符
        content = content.replaceFirst(Pattern.quote("advanced_behavior " + name),"advanced_behavior " + BEHAVIOR_NAME_PLACEHOLDER);

        // 2.中文名(使用标签内的name，如果name在标签外则不处理)
        Matcher nameMatcher = NAME_PATTERN.matcher(innerContent);
        if (nameMatcher.find()) {
            String chineseName = nameMatcher.group(1).trim();
            behaviorScript.setChineseName(chineseName);
            content = content.replaceFirst(Pattern.quote("name " + chineseName),"name " + BEHAVIOR_NAME_CN_PLACEHOLDER);
        } else {
            // 未匹配到 name，加一行name
            content = content.replaceFirst(Pattern.quote("advanced_behavior " + BEHAVIOR_NAME_PLACEHOLDER),"$0\n    name " + BEHAVIOR_NAME_CN_PLACEHOLDER);
            behaviorScript.setChineseName(name);
        }

        // 3.解析变量
        List<BehaviorParam> behaviorParams = parseVariables(content);
        behaviorScript.setVariables(behaviorParams);

        // 4.整个块内容
        String replaceContent = content.replaceAll(VAR_BLOCK_REGEX, PLACEHOLDER);
        behaviorScript.setContent(replaceContent);
        return behaviorScript;
    }

    /**
     * 移除 script_variables 节点以及 name
     * @param content 内容
     * @return 剩余节点内容
     */
    private String parseBehaviorNodeContent(String content) throws Exception {
        BufferedReader reader = new BufferedReader(new StringReader(content));
        List<String> resultLines = new ArrayList<>();
        String line;
        boolean inScriptVariable = false;
        while ((line = reader.readLine()) != null) {
            String trimmedLine = line.trim();

            // 1.跳过 name 行
            if (trimmedLine.startsWith("name")) {
                continue;
            }
            // 2.处理 script_variables 行
            if (trimmedLine.equals(BehaviorCategoryConstant.SCRIPT_VARIABLES)) {
                inScriptVariable = true;
                continue;
            }
            if (trimmedLine.equals(BehaviorCategoryConstant.END_SCRIPT_VARIABLES)) {
                inScriptVariable = false;
                continue;
            }
            if (inScriptVariable) {
                continue;
            }
            // 跳过根节点标签
            if (trimmedLine.startsWith(BehaviorCategoryConstant.ADVANCED_BEHAVIOR)) {
                continue;
            }
            if (trimmedLine.equals(BehaviorCategoryConstant.END_ADVANCED_BEHAVIOR)) {
                continue;
            }
            resultLines.add(line);
        }
        if (CollUtils.isEmpty(resultLines)) {
            return null;
        }
        return StrUtils.join("\n",resultLines);
    }

    private String parseVariables0(String scriptContent) {
        JSONArray jsonArray = new JSONArray();
        boolean inVariables = false;
        String[] lines = scriptContent.split("\n");
        for (String line : lines) {
            String trimLine = line.trim();
            if (trimLine.startsWith(SCRIPT_VARIABLES)) {
                inVariables = true;
                continue;
            }
            if (inVariables && trimLine.startsWith(END_SCRIPT_VARIABLES)) {
                inVariables = false;
                continue;
            }
            if (inVariables) {
                Matcher matcher = VARIABLES_PATTERN.matcher(trimLine);
                if (matcher.find()) {
                    JSONObject varJSON = new JSONObject();
                    varJSON.put("type",matcher.group(1));
                    varJSON.put("declaration",matcher.group(2));
                    varJSON.put("value",matcher.group(3));
                    varJSON.put("label",matcher.group(5));
                    varJSON.put("unit",matcher.group(7));
                    jsonArray.add(varJSON);
                }
            }
        }
        return JSONObject.toJSONString(jsonArray);
    }

    private List<BehaviorParam> parseVariables(String scriptContent) {
        Matcher matcher = SCRIPT_VARS_PATTERN.matcher(scriptContent);
        if (!matcher.find()) {
            return null;
        }
        String varsBlock = matcher.group(1).trim();
        String[] lines = varsBlock.split("\\R");

        List<BehaviorParam> result = new ArrayList<>();
        BehaviorParam behaviorParam;
        int sort = 1;
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;

            Matcher varMatcher = VARIABLES_PATTERN.matcher(line);
            if (!varMatcher.matches()) continue;

            behaviorParam = new BehaviorParam();
            result.add(behaviorParam);
            behaviorParam.setSort(sort++);
            behaviorParam.setIsEditable("0");

            String group = varMatcher.group(1);
            if (StrUtils.isNotBlank(group) && group.startsWith("extern")) {
                behaviorParam.setIsEditable("1");
            }

            String type = varMatcher.group(2);
            behaviorParam.setParamType(type);

            String name = varMatcher.group(3);
            behaviorParam.setParamName(name);

            String value = varMatcher.group(4) != null ? varMatcher.group(4).trim() : null;
            behaviorParam.setParamValue(value);


            String comment = varMatcher.group(5);
            behaviorParam.setRemark(comment);
            // 为空说明不存在 #label
            if (StrUtils.isNotBlank(comment)) {
                Matcher labelMatcher = LABEL_PATTERN.matcher(comment);

                // label 为空不加入集合
                if (!labelMatcher.find()) {
                    continue;
                }
                behaviorParam.setLabel(labelMatcher.group(1).trim());

                Matcher unitMatcher = UNIT_PATTERN.matcher(comment);
                if (unitMatcher.find()) {
                    behaviorParam.setParamUnit(unitMatcher.group(1).trim());
                }

                JSONObject validateJSON = new JSONObject();

                Matcher maxMatcher = MAX_PATTERN.matcher(comment);
                if (maxMatcher.find()) {
                    validateJSON.put("max",maxMatcher.group(1).trim());
                }

                Matcher minMatcher = MIN_PATTERN.matcher(comment);
                if (minMatcher.find()) {
                    validateJSON.put("min",minMatcher.group(1).trim());
                }
                behaviorParam.setValidate(JSON.toJSONString(validateJSON));
            }
        }
        return result;
    }

    private Long saveBehaviorLibrary(Long groupId, String behaviorName, String behaviorType,List<BehaviorParam> behaviorParamList,String script,String fullPath) {
        BehaviorLibrarySaveRequest behaviorLibrarySaveRequest = new BehaviorLibrarySaveRequest();
        behaviorLibrarySaveRequest.setBehaviorName(behaviorName);
        behaviorLibrarySaveRequest.setBehaviorType(behaviorType);
        behaviorLibrarySaveRequest.setGroupId(groupId);
        behaviorLibrarySaveRequest.setVariables(behaviorParamList);
        behaviorLibrarySaveRequest.setScript(script);
        behaviorLibrarySaveRequest.setFullPath(fullPath);
        behaviorLibrarySaveRequest.setIsExportOperator(Boolean.TRUE);
        return behaviorLibraryService.create(behaviorLibrarySaveRequest);
    }

    private static String extractProcessorName(String scriptContent) {
        Matcher matcher = PROCESSOR_PATTERN.matcher(scriptContent);
        if (matcher.find()) {
            return matcher.group(1);
        }
        throw new ServiceException("解析 processor 名称失败");
    }

    private static List<Path> extractProcessorPathFromSetup(Path setupPath,List<String> lines) throws IOException {
        List<Path> processorPaths = new ArrayList<>();
        for (String line : lines) {
            Matcher matcher = INCLUDE_ONCE_PATTERN.matcher(line.trim());
            if (matcher.matches()) {
                String relativePath = matcher.group(1);
                Path processorPath = setupPath.getParent().resolve(relativePath).normalize();
                if (Files.exists(processorPath) && Files.isRegularFile(processorPath)) {
                    processorPaths.add(processorPath);
                } else {
                    throw new ServiceException("Processor 文件不存在" + processorPath);
                }
            }
        }
        return processorPaths;
    }

    private static void readSetupTxtAndGetFilePath(Path setupPath) throws IOException {
        List<String> lines = readTxtContent(setupPath);
        for (String line : lines) {
            Matcher matcher = INCLUDE_ONCE_PATTERN.matcher(line.trim());
            if (matcher.matches()) {
                String relativePath = matcher.group(1);
                // 读取子目录文件
                Path includePath = setupPath.getParent().resolve(relativePath).normalize();
                List<String> includeLines = readTxtContent(setupPath);

            }
        }
    }

    private static Path unzip(MultipartFile file) {
        String filePath = LocalCacheUtil.obtainBehaviorCacheRandomPath();
        ZipUtil.unzip(file,filePath);
        log.info("行为库解压文件地址:{}",filePath);
        return Paths.get(filePath);
    }

    private static Path validateSetupTxtExist(Path rootPath) {
        File file = rootPath.toFile();
        File[] files = file.listFiles();
        if (files == null || files.length == 0) {
            throw new ServiceException("文件不存在");
        }
        File rootFile = files[0];
        Path setupPath = Paths.get(rootFile.getPath(), SET_UP);
        boolean exists = Files.exists(setupPath) && Files.isRegularFile(setupPath);
        if (!exists) {
            throw new ServiceException("不存在setup.txt,请补充后再次导入");
        }
        return rootFile.toPath();
    }

    private static List<String> readTxtContent(Path path) throws IOException {
        return Files.readAllLines(path, StandardCharsets.UTF_8);
    }

    private static String readTxtContentString(Path path) throws IOException {
        List<String> lines = readTxtContent(path);
        return StrUtils.join("\n",lines).trim();
    }

    public void parseProcessor(String processorScript,Long behaviorId) {
        Map<String,BehaviorScript> scriptMap = buildBehaviorScriptFileMap(behaviorId);
        // 校验并获取节点信息
        Map<String,BehaviorScript> includeMap = validateIncludeExist(processorScript,scriptMap);
        // 提取 processor 名称
        String processorName = extractProcessorName(processorScript);
        // 解析变量
        List<BehaviorParam> behaviorParams = parseVariables(processorScript);
        // 替换占位符
        processorScript = processorScript.replaceAll(INCLUDE_REGEX,PROCESSOR_INCLUDE_PLACEHOLDER);
        processorScript = replaceBehaviorScript(processorScript,processorName);
        String processorScriptVar = processorScript;
        processorScript = processorScript.replaceAll(ADVANCED_BEHAVIOR_TREE_PLACEHOLDER_REGEX,PROCESSOR_ADVANCED_BEHAVIOR_TREE_PLACEHOLDER);
        // 更新主表
        BehaviorLibraryEditRequest request = new BehaviorLibraryEditRequest();
        request.setId(behaviorId);
        request.setBehaviorName(processorName);
        request.setScript(processorScript);
        request.setVariables(behaviorParams);
        behaviorLibraryService.update(request);

        // 删除节点数据(后续需重新生成,include_once 可能会变)
        behaviorScriptFileService.deleteByBehaviorIdAndBusinessType(behaviorId);
        // 更新节点信息
        parseBehaviorTree(includeMap,processorScriptVar,behaviorId);
    }

    private Map<String, BehaviorScript> buildBehaviorScriptFileMap(Long behaviorId) {
        List<BehaviorScriptFile> allNodes = behaviorScriptFileService.selectListByBehaviorId(behaviorId);
        if (CollUtils.isEmpty(allNodes)) {
            return Collections.emptyMap();
        }
        // 2.构建节点 Map
        Map<Long,BehaviorScriptFile> nodeByIdMap = CollUtils.listToMap(allNodes,BehaviorScriptFile::getId, Function.identity());
        // 3.过滤除所有文件节点
        List<BehaviorScriptFile> fileNodes = CollUtils.filter(allNodes, item -> "1".equals(item.getDirection()));

        fileNodes = CollUtils.filterToList(fileNodes,item -> !BehaviorParamBusinessTypeEnum.BEHAVIOR.getBusinessType().equals(item.getBusinessType()));
        // 4.为每个文件节点拼接全路径，并构建结果 Map
        Map<String,BehaviorScript> result = new HashMap<>();
        for (BehaviorScriptFile fileNode : fileNodes) {
            String fullPath = buildFullPath(fileNode.getId(),nodeByIdMap);

            BehaviorScript script = buildBehaviorNodeLinkScript(fileNode);

            result.put(fullPath,script);
        }
        return result;
    }

    private BehaviorScript buildBehaviorNodeLinkScript(BehaviorScriptFile fileNode) {
        // 为空说明未被引用,直接解析
        if (ObjectUtil.isNull(fileNode.getBusinessId())) {
            return parseBehaviorNode(fileNode.getScript());
        }
        BehaviorScript behaviorScript = new BehaviorScript();
        BehaviorNodeLinkInfoVO nodeLink = behaviorNodeLinkService.getInfo(fileNode.getBusinessId());
        List<BehaviorParam> behaviorParams = behaviorParamService.selectBehaviorParamByBusinessIdAndBusinessType(fileNode.getBusinessId(), BehaviorParamBusinessTypeEnum.NODE_LINK.getBusinessType());
        behaviorScript.setEnglishName(nodeLink.getNodeName());
        behaviorScript.setChineseName(nodeLink.getNodeNameCn());
        behaviorScript.setNodeType(nodeLink.getNodeType());
        behaviorScript.setContent(nodeLink.getScript());
        behaviorScript.setVariables(behaviorParams);
        return behaviorScript;
    }

    private String buildFullPath(Long fileId, Map<Long, BehaviorScriptFile> nodeByIdMap) {
        List<String> pathSegments = new ArrayList<>();
        Long currentId = fileId;
        // 向上遍历父节点，收集路径段
        while (currentId != null && currentId > 0) {
            BehaviorScriptFile currentNode = nodeByIdMap.get(currentId);
            if (currentNode == null) {
                break;
            }
            pathSegments.add(currentNode.getName());
            currentId = currentNode.getParentId();
        }
        Collections.reverse(pathSegments);
        return String.join("/",pathSegments);
    }

    private Map<String, BehaviorScript> validateIncludeExist(String processorScript,Map<String,BehaviorScript> scriptMap) {
        Map<String,BehaviorScript> includeMap = new HashMap<>();

        for (String line : processorScript.split("\n")) {
            String trimLine = line.trim();
            if (trimLine.isEmpty()) continue;

            Matcher matcher = INCLUDE_ONCE_PATTERN.matcher(trimLine);
            if (matcher.find()) {
                String fullPath = matcher.group(1);

                if (!scriptMap.containsKey(fullPath)) {
                    throw new ServiceException("引用节点不存在");
                }

                BehaviorScript behaviorScript = scriptMap.get(fullPath);
                behaviorScript.setFullPath(fullPath);
                includeMap.put(behaviorScript.getEnglishName(),behaviorScript);
            }
        }
        return includeMap;
    }

    private BehaviorScript convertBehaviorScript(BehaviorNodeLinkInfoVO behaviorNodeLinkInfoVO) {
        BehaviorScript script = new BehaviorScript();
        script.setEnglishName(behaviorNodeLinkInfoVO.getNodeName());
        script.setChineseName(behaviorNodeLinkInfoVO.getNodeNameCn());
        script.setNodeType(behaviorNodeLinkInfoVO.getNodeType());
        script.setContent(behaviorNodeLinkInfoVO.getScript());
        script.setFullPath(behaviorNodeLinkInfoVO.getFullPath());
        return script;
    }

    private void parseBehaviorTree(Map<String,BehaviorScript> includeMap,String scriptContent, Long behaviorId){
        // 删除行为节点数据
        behaviorNodeLinkService.deleteByBehaviorId(behaviorId);

        Matcher matcher = ADVANCED_BEHAVIOR_TREE_PATTERN.matcher(scriptContent);
        if (!matcher.find()) {
            return;
        }
        String script = matcher.group(0);
        BehaviorScript behaviorScript = doParseBehaviorTree(script);
        updateBehaviorNodeLinkList(behaviorScript,includeMap,behaviorId,0L,new AtomicInteger(1));
        // 移除未被引用脚本数据
        List<String> fullPathList = includeMap.values().stream().map(BehaviorScript::getFullPath).collect(Collectors.toList());
//        behaviorScriptFileService.deleteByFullPathAndBehaviorId(fullPathList,behaviorId);
    }

    private void updateBehaviorNodeLinkList(BehaviorScript behaviorScript, Map<String, BehaviorScript> includeMap, Long behaviorId, Long parentId, AtomicInteger sort) {
        BehaviorNodeLinkSaveRequest request = getBehaviorNodeLinkSaveRequest(behaviorScript, behaviorId, parentId, sort);
        handlerScript(request,includeMap,behaviorScript);
        Long behaviorParentId = behaviorNodeLinkService.createBehaviorNodeLink(request);
        behaviorScriptFileService.create(request.getFullPath(),behaviorId,behaviorParentId,BehaviorParamBusinessTypeEnum.NODE_LINK.getBusinessType(), null);

        List<BehaviorScript> children = behaviorScript.getChildren();
        sort = new AtomicInteger(1);
        for (BehaviorScript child : children) {
            updateBehaviorNodeLinkList(child,includeMap,behaviorId,behaviorParentId,sort);
        }
    }

    private void handlerScript(BehaviorNodeLinkSaveRequest request, Map<String, BehaviorScript> includeMap, BehaviorScript behaviorScript) {
        Integer nodeType = behaviorScript.getNodeType();
        // 非节点,返回
        if (!Objects.equals(BehaviorNodeTypeEnum.NODE.getCode(), nodeType)) {
            return;
        }
        String nodeName = behaviorScript.getEnglishName();
        if (!includeMap.containsKey(nodeName)) {
            throw new ServiceException("引用节点不存在");
        }
        // 原数据库脚本
        BehaviorScript script = includeMap.get(nodeName);
        request.setScript(script.getContent());
        request.setNodeNameCn(script.getChineseName());
        request.setNodeType(script.getNodeType());
        request.setFullPath(script.getFullPath());
        request.setVariables(script.getVariables());
    }
}
