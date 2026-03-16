package com.vire.code.behavior.utils;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.base.utils.ZipUtil;
import com.vire.code.behavior.entity.form.v2.behavior.library.BehaviorLibrarySaveRequest;
import com.vire.code.behavior.entity.form.v2.behavior.link.BehaviorNodeLinkSaveRequest;
import com.vire.code.behavior.enums.v2.BehaviorNodeTypeEnum;
import com.vire.code.behavior.service.v2.IBehaviorLibraryService;
import com.vire.code.behavior.service.v2.IBehaviorNodeLinkService;
import com.vire.code.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 解析行为工具类
 */
@Slf4j
@Component
public class AnalysisBehaviorFileUtil {

    private static final String SET_UP = "setup.txt";

    private static final String SCRIPT_VARIABLES = "script_variables";

    private static final String END_SCRIPT_VARIABLES = "end_" + SCRIPT_VARIABLES;

    private static final String ADVANCED_BEHAVIOR_TREE = "advanced_behavior_tree";

    private static final String END_ADVANCED_BEHAVIOR_TREE = "end_" + ADVANCED_BEHAVIOR_TREE;



    /** include_once 正则 */
    private static final Pattern INCLUDE_ONCE_PATTERN = Pattern.compile("^include_once\\s+(.+/([^/]+))$");

    /** 变量正则 */
    private static final Pattern VARIABLES_PATTERN = Pattern.compile("(\\w+)\\s+(\\w+)\\s*=\\s*([^;]+?);\\s*(#label\\s*(.+?))?\\s*(#unit\\s*(.+?))?$");

    /** 逻辑节点正则 */
    private static final Pattern NODE_PATTERN = Pattern.compile("(sequence|selector|parallel|advanced_behavior_tree\\s+([a-zA-Z0-9_]+))");

    /** 结束节点正则 */
    private static final Pattern END_NODE_PATTERN = Pattern.compile("^end_(sequence|selector|parallel|advanced_behavior_tree)");

    /** 子节点正则 */
    private static final Pattern ACTION_PATTERN = Pattern.compile("behavior_node\\s+([a-zA-Z0-9_])+");

    /** processor 正则 */
    private static final Pattern PROCESSOR_PATTERN = Pattern.compile("^processor\\s+(\\S+)\\s+(\\S+)$");

    private Deque<Long> nodeStack = new LinkedList<>();

    private final IBehaviorLibraryService behaviorLibraryService;

    private final IBehaviorNodeLinkService behaviorNodeLinkService;

    public AnalysisBehaviorFileUtil(IBehaviorLibraryService behaviorLibraryService, IBehaviorNodeLinkService behaviorNodeLinkService) {
        this.behaviorLibraryService = behaviorLibraryService;
        this.behaviorNodeLinkService = behaviorNodeLinkService;
    }


    public void analysisFile(MultipartFile file,Long groupId) throws IOException {
        // 1.解压文件
        Path rootPath = unzip(file);
        // 2.校验文件是否存在
        Path setupPath = validateSetupTxtExist(rootPath);
        // 3.提取所有 include
        List<Path> processorPaths = extractProcessorPathFromSetup(setupPath);
        // 4.逐个解析每个 processor
        for (Path processorPath : processorPaths) {
            parseProcessor(processorPath,rootPath,groupId);
        }
    }

    private void parseProcessor(Path processorPath,Path rootPath,Long groupId) throws IOException {
        String scriptContent = readTxtContentString(processorPath);
        // 收集 include_once 映射
        Map<String,String> includeMap = collectIncludeMap(rootPath,scriptContent);
        // 提取 processor 名称
        String[] procInfo = extractProcessorName(scriptContent);
        // 收集其他脚本
        String otherScript = collectAttrLines(scriptContent);
        // 保存主表
        Long behaviorId = saveBehaviorLibrary(groupId, procInfo[0], procInfo[1]);
        // 解析变量
        String varJSON = parseVariables(scriptContent);
        // 初始化默认 ROOT 节点
        Long behaviorNodeLinkId = initDefaultRoot(behaviorId, varJSON, otherScript);
        // 解析节点
        parseNodes(includeMap,scriptContent,behaviorId,behaviorNodeLinkId);
    }

    private Map<String, String> collectIncludeMap(Path rootPath,String scriptContent) throws IOException {
        Map<String,String> includeMap = new HashMap<>();

        for (String line : scriptContent.split("\n")) {
            String trimLine = line.trim();
            if (trimLine.isEmpty()) continue;

            Matcher matcher = INCLUDE_ONCE_PATTERN.matcher(trimLine);
            if (matcher.find()) {
                String fullPath = matcher.group(1);
                String fileName = matcher.group(2);
                String nodeName = fileName.replace(".txt", "");
                Path filePath = rootPath.resolve(fullPath);
                String fileContent = readTxtContentString(filePath);
                includeMap.put(nodeName,fileContent);
            }
        }
        return includeMap;
    }

    private Long initDefaultRoot(Long behaviorId, String varJSON, String otherScript) {
        return saveBehaviorNodeLink(behaviorId,"ROOT","ROOT",BehaviorNodeTypeEnum.ROOT.getCode(), 0L,otherScript,varJSON,1);
    }

    private Long saveBehaviorNodeLink(Long behaviorId,String nodeName,String nodeNameCn,Integer nodeType,Long parentId,String script,String variables,Integer sort) {
        BehaviorNodeLinkSaveRequest saveRequest = new BehaviorNodeLinkSaveRequest();
        saveRequest.setBehaviorId(behaviorId);
        saveRequest.setVariables(variables);
        saveRequest.setScript(script);
        saveRequest.setNodeName(nodeName);
        saveRequest.setNodeNameCn(nodeNameCn);
        saveRequest.setNodeType(nodeType);
        saveRequest.setParentId(parentId);
        saveRequest.setSort(sort);
        return behaviorNodeLinkService.create(saveRequest);
    }

    private String collectAttrLines(String script) {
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
        return StrUtils.join("\n",lines);
    }

    private void parseNodes(Map<String,String> includeMap,String scriptContent, Long behaviorId,Long rootNodeId) {
        nodeStack.clear();
        // 根节点入栈,作为第一层父节点
        nodeStack.push(rootNodeId);

        String[] lines = scriptContent.split("\n");
        for (String line : lines) {
            String trimLine = line.trim();
            Matcher nodeMatcher = NODE_PATTERN.matcher(trimLine);
            Matcher actionMatcher = ACTION_PATTERN.matcher(trimLine);
            Matcher endMatcher = END_NODE_PATTERN.matcher(trimLine);

            // 1.组合节点: sequence/selector/parallel/advanced_behavior_tree
            if (nodeMatcher.find()) {
                // 取栈顶作为父节点
                Long parentId = nodeStack.peek();
            }

            // 行为节点:直接创建
            if (actionMatcher.find()) {
                Long parentId = nodeStack.peek();
                String nodeName = actionMatcher.group(1);
                String script = includeMap.getOrDefault(nodeName, null);
//                saveBehaviorNodeLink(behaviorId,)
            }
        }
    }

    private String parseVariables(String scriptContent) {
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

    private Long saveBehaviorLibrary(Long groupId, String behaviorName, String behaviorType) {
        BehaviorLibrarySaveRequest behaviorLibrarySaveRequest = new BehaviorLibrarySaveRequest();
        behaviorLibrarySaveRequest.setBehaviorName(behaviorName);
        behaviorLibrarySaveRequest.setBehaviorType(behaviorType); // TODO 待转换
        behaviorLibrarySaveRequest.setGroupId(groupId);
        return behaviorLibraryService.create(behaviorLibrarySaveRequest);
    }

    private static String[] extractProcessorName(String scriptContent) {
        Matcher matcher = PROCESSOR_PATTERN.matcher(scriptContent);
        if (matcher.find()) {
            return new String[]{matcher.group(1),matcher.group(2)};
        }
        throw new ServiceException("解析 processor 名称失败");
    }

    private static List<Path> extractProcessorPathFromSetup(Path setupPath) throws IOException {
        List<String> lines = readTxtContent(setupPath);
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
        Path setupPath = rootPath.resolve(SET_UP);
        boolean exists = Files.exists(setupPath) && Files.isRegularFile(setupPath);
        if (!exists) {
            throw new ServiceException("不存在setup.txt,请补充后再次导入");
        }
        return setupPath;
    }

    private static List<String> readTxtContent(Path path) throws IOException {
        return Files.readAllLines(path, StandardCharsets.UTF_8);
    }

    private static String readTxtContentString(Path path) throws IOException {
        List<String> lines = readTxtContent(path);
        return StrUtils.join("\n",lines);
    }
}
