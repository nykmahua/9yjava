package com.vire.code.behavior.service.v2;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.vire.code.base.feign.entity.vo.BehaviorLibraryInfoVO;
import com.vire.code.base.feign.entity.vo.BehaviorScriptJSONVO;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.FileUtils;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.behavior.entity.form.v2.behavior.library.BehaviorEditScriptRequest;
import com.vire.code.behavior.entity.form.v2.behavior.library.BehaviorLibraryImportRequest;
import com.vire.code.behavior.entity.form.v2.behavior.link.BehaviorNodeLinkBatchSaveRequest;
import com.vire.code.behavior.entity.form.v2.node.library.NodeLibraryEditRequest;
import com.vire.code.behavior.entity.form.v2.node.library.NodeLibraryEditScriptRequest;
import com.vire.code.behavior.entity.form.v2.node.library.NodeLibraryImportRequest;
import com.vire.code.behavior.entity.form.v2.node.library.NodeLibrarySaveRequest;
import com.vire.code.behavior.entity.model.v2.BehaviorLibrary;
import com.vire.code.behavior.entity.model.v2.BehaviorNodeLink;
import com.vire.code.behavior.entity.model.v2.BehaviorScriptFile;
import com.vire.code.behavior.entity.model.v2.NodeGroup;
import com.vire.code.behavior.enums.v2.BehaviorParamBusinessTypeEnum;
import com.vire.code.behavior.utils.AnalysisBehaviorFileUtil;
import com.vire.code.behavior.utils.BehaviorScriptUtils;
import com.vire.code.exception.ServiceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

@Service("behaviorFacade")
public class BehaviorFacade {

    @Resource
    private AnalysisBehaviorFileUtil analysisBehaviorFileUtil;

    @Resource
    private BehaviorScriptUtils behaviorScriptUtils;

    @Resource
    private IBehaviorLibraryService behaviorLibraryService;

    @Resource
    private IBehaviorNodeLinkService behaviorNodeLinkService;

    @Resource
    private IBehaviorScriptFileService behaviorScriptFileService;

    @Resource
    private INodeLibraryService nodeLibraryService;

    @Resource
    private INodeGroupService nodeGroupService;

    @Transactional(rollbackFor = Exception.class)
    public void importBehavior(BehaviorLibraryImportRequest importRequest) throws Exception {
        MultipartFile[] files = importRequest.getFiles();
        for (MultipartFile file : files) {
            analysisBehaviorFileUtil.analysisFile(file,importRequest.getGroupId());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void importNode(NodeLibraryImportRequest importRequest) throws Exception {
        for (MultipartFile file : importRequest.getFiles()) {
            String content = FileUtils.readTxtFileContent(file);
            AnalysisBehaviorFileUtil.BehaviorScript behaviorScript = analysisBehaviorFileUtil.parseBehaviorNode(content);

            NodeGroup nodeGroup = nodeGroupService.validateExist(importRequest.getGroupId());

            NodeLibrarySaveRequest request = new NodeLibrarySaveRequest();
            request.setNodeName(behaviorScript.getEnglishName());
            request.setNodeNameCn(behaviorScript.getChineseName());
            request.setGroupId(importRequest.getGroupId());
            request.setScript(behaviorScript.getContent());
            request.setVariables(behaviorScript.getVariables());
            request.setNodeType(nodeGroup.getNodeGroupType());
            nodeLibraryService.create(request);
        }

    }

    @Transactional(rollbackFor = Exception.class)
    public void editNodeLibraryScript(NodeLibraryEditScriptRequest editScriptRequest){
        AnalysisBehaviorFileUtil.BehaviorScript behaviorScript = analysisBehaviorFileUtil.parseBehaviorNode(editScriptRequest.getScript());

        NodeLibraryEditRequest request = new NodeLibraryEditRequest();
        request.setScript(behaviorScript.getContent());

        // 如果节点名称不为空，说明是正常标签
        if (StrUtils.isNotBlank(behaviorScript.getEnglishName())) {
            request.setNodeName(behaviorScript.getEnglishName());
            request.setNodeNameCn(behaviorScript.getChineseName());
            request.setVariables(behaviorScript.getVariables());
        }
        request.setId(editScriptRequest.getNodeId());
        nodeLibraryService.update(request);
    }

    @Transactional(rollbackFor = Exception.class)
    public void editBehaviorLibraryScript(BehaviorEditScriptRequest editScriptRequest) {
        List<BehaviorEditScriptRequest.BehaviorEditScript> editScriptList = editScriptRequest.getEditScriptList();
        // 1. 查询 setup 文件
        BehaviorScriptFile behaviorScriptFile = behaviorScriptFileService.getSetupBehaviorScriptFile(editScriptRequest.getBehaviorId());
        // 2. 处理 setup 脚本
        List<BehaviorEditScriptRequest.BehaviorEditScript> setupEditScripts = CollUtils.filterToList(editScriptList, item -> item.getId().equals(behaviorScriptFile.getId()));
        if (CollUtils.isNotEmpty(setupEditScripts)) {
            String script = setupEditScripts.get(0).getScript();
            behaviorScriptFile.setScript(script);
            behaviorScriptFileService.updateById(behaviorScriptFile);
        }
        // 3. 获取 setup 引用的文件
        String includePath = extractIncludePath(behaviorScriptFile.getScript());
        // 4. 查询行为库信息
        BehaviorLibraryInfoVO libraryInfo = behaviorLibraryService.getInfo(editScriptRequest.getBehaviorId());
        // 5. 处理引用文件数据
        handlerIncludeProcessor(setupEditScripts,editScriptList,includePath,libraryInfo);
    }

    private void handlerIncludeProcessor(List<BehaviorEditScriptRequest.BehaviorEditScript> setupEditScripts,List<BehaviorEditScriptRequest.BehaviorEditScript> editScriptList,String includePath, BehaviorLibraryInfoVO libraryInfo) {
        // 1. 查询 processor 节点
        includePath = includePath.split(" ")[1];
        BehaviorScriptFile behaviorScriptFile = behaviorScriptFileService.getByFullPathAndBehaviorId(includePath,libraryInfo.getId());
        // 2. 过滤普通节点
        List<BehaviorEditScriptRequest.BehaviorEditScript> behaviorEditScripts = CollUtils.filterToList(editScriptList, item -> {
            if (CollUtils.isNotEmpty(setupEditScripts)) {
                return !item.getId().equals(setupEditScripts.get(0).getId());
            }
            return !item.getId().equals(behaviorScriptFile.getId());
        });
        // 3. 转换 ID
        List<Long> behaviorScriptFileIdList = CollUtils.mapToList(behaviorEditScripts, BehaviorEditScriptRequest.BehaviorEditScript::getId);
        // 4. 优先处理普通节点
        handlerParseNode(behaviorEditScripts,behaviorScriptFileIdList,libraryInfo);
        // 5. 判断本次是否修改 processor 节点数据
        List<BehaviorEditScriptRequest.BehaviorEditScript> processorEditScripts = CollUtils.filterToList(editScriptList, item -> item.getId().equals(behaviorScriptFile.getId()));
        // 6. 用于标识本次修改 processor 数据
        String processorScript = "";
        // 本次修改 processor 数据
        if (!processorEditScripts.isEmpty()) {
            processorScript = processorEditScripts.get(0).getScript();
        } else {
            List<BehaviorScriptJSONVO.BehaviorVariable> variables = BeanUtil.copyToList(libraryInfo.getVariables(), BehaviorScriptJSONVO.BehaviorVariable.class);
            List<BehaviorScriptJSONVO.BehaviorNodeLinkInfo> nodeLinkInfos = BeanUtil.copyToList(libraryInfo.getBehaviorNodeLinkList(),BehaviorScriptJSONVO.BehaviorNodeLinkInfo.class);
            processorScript = behaviorScriptUtils.replaceProcessorScript(libraryInfo.getOriginalScript(),libraryInfo.getBehaviorName(),variables,nodeLinkInfos,libraryInfo.getId());
        }
        analysisBehaviorFileUtil.parseProcessor(processorScript,libraryInfo.getId());
    }

    private String extractIncludePath(String script) {
        String[] lines = script.split("\n");
        for (String line : lines) {
            if (!line.startsWith("#") && line.startsWith("include")) {
                return line;
            }
        }
        throw new ServiceException("提取setup文件include失败");
    }

    private void handlerParseNode(List<BehaviorEditScriptRequest.BehaviorEditScript> editScriptList,List<Long> behaviorScriptFileIdList,BehaviorLibraryInfoVO libraryInfo) {
        if (CollUtils.isEmpty(editScriptList) || CollUtils.isEmpty(behaviorScriptFileIdList)) {
            return;
        }
        List<BehaviorScriptFile> behaviorScriptFiles = behaviorScriptFileService.listByIds(behaviorScriptFileIdList);
        if (CollUtils.isEmpty(behaviorScriptFiles)) {
            throw new ServiceException("行为脚本文件不存在");
        }
        Map<Long, BehaviorScriptFile> scriptFileMap = CollUtils.listToMap(behaviorScriptFiles, BehaviorScriptFile::getId);
        for (BehaviorEditScriptRequest.BehaviorEditScript behaviorEditScript : editScriptList) {
            Long behaviorScriptFileId = behaviorEditScript.getId();

            if (!scriptFileMap.containsKey(behaviorScriptFileId)) {
                throw new ServiceException("行为脚本文件不存在");
            }
            String script = behaviorEditScript.getScript();
            BehaviorScriptFile scriptFile = scriptFileMap.get(behaviorScriptFileId);

            // 业务 ID 为空，说明是未被引用节点,直接修改脚本值
            if (ObjectUtil.isNull(scriptFile.getBusinessId())) {
                scriptFile.setScript(script);
                continue;
            }

            // 默认都是节点
            AnalysisBehaviorFileUtil.BehaviorScript behaviorScript = analysisBehaviorFileUtil.parseBehaviorNode(script);
            behaviorNodeLinkService.update(scriptFile.getBusinessId(),behaviorScript);
        }
    }

    public void create(@Valid BehaviorNodeLinkBatchSaveRequest request) {
        // 保存节点
        behaviorNodeLinkService.create(request);

        // 保存 processor 脚本
        BehaviorLibrary behaviorLibrary = behaviorLibraryService.getById(request.getBehaviorId());
        String script = behaviorLibrary.getScript();

        script = getMissingPlaceholders(script);
        behaviorLibrary.setScript(script);
        behaviorLibraryService.updateById(behaviorLibrary);

    }

    private String getMissingPlaceholders(String script) {
        if (StrUtils.isBlank(script)) {
            return script;
        }
        boolean needInclude = !script.contains(AnalysisBehaviorFileUtil.PROCESSOR_INCLUDE_PLACEHOLDER);
        boolean needVariables = !script.contains(AnalysisBehaviorFileUtil.PROCESSOR_VARIABLES_PLACEHOLDER);
        boolean needBehaviorTree = !script.contains(AnalysisBehaviorFileUtil.PROCESSOR_ADVANCED_BEHAVIOR_TREE_PLACEHOLDER);
        if (!needInclude && !needVariables && !needBehaviorTree) {
            return script;
        }

        // 按行处理
        String[] lines = script.split("\n");
        StringBuilder sb = new StringBuilder();
        boolean includeAdded = false;
        boolean variablesAdded = false;
        boolean behaviorTreeAdded = false;
        for (String line : lines) {
            // 判断是否是 end_processor 行，如果需要插入，就在它前面插入
            if (line.trim().startsWith("end_processor") && needBehaviorTree && !behaviorTreeAdded) {
                sb.append("  ").append(AnalysisBehaviorFileUtil.PROCESSOR_ADVANCED_BEHAVIOR_TREE_PLACEHOLDER).append("\n");
                behaviorTreeAdded = true;
            }
            if (line.trim().startsWith("processor") && needInclude && !includeAdded) {
                sb.append(AnalysisBehaviorFileUtil.PROCESSOR_INCLUDE_PLACEHOLDER).append("\n");
                includeAdded = true;
            }
            sb.append(line);
            if (line.trim().startsWith("processor") && needVariables && !variablesAdded) {
                sb.append("\n").append("  ").append(AnalysisBehaviorFileUtil.PROCESSOR_VARIABLES_PLACEHOLDER).append("\n");
                variablesAdded = true;
            }
        }
        return sb.toString();
    }
}
