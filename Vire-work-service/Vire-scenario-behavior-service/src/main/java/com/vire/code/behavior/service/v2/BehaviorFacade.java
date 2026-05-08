package com.vire.code.behavior.service.v2;

import com.vire.code.base.utils.FileUtils;
import com.vire.code.behavior.entity.form.v2.behavior.library.BehaviorLibraryImportRequest;
import com.vire.code.behavior.entity.form.v2.node.library.NodeLibraryImportRequest;
import com.vire.code.behavior.entity.form.v2.node.library.NodeLibrarySaveRequest;
import com.vire.code.behavior.utils.AnalysisBehaviorFileUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;

@Service("behaviorFacade")
public class BehaviorFacade {

    @Resource
    private AnalysisBehaviorFileUtil analysisBehaviorFileUtil;

    @Resource
    private INodeLibraryService nodeLibraryService;

    @Transactional(rollbackFor = Exception.class)
    public void importBehavior(BehaviorLibraryImportRequest importRequest) throws Exception {
        MultipartFile[] files = importRequest.getFiles();
        for (MultipartFile file : files) {
            analysisBehaviorFileUtil.analysisFile(file,importRequest.getGroupId());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void importNode(NodeLibraryImportRequest importRequest) throws Exception {
        String content = FileUtils.readTxtFileContent(importRequest.getFile());
        AnalysisBehaviorFileUtil.BehaviorScript behaviorScript = analysisBehaviorFileUtil.parseBehaviorNode(content);

        NodeLibrarySaveRequest request = new NodeLibrarySaveRequest();
        request.setNodeName(behaviorScript.getEnglishName());
        request.setNodeNameCn(behaviorScript.getChineseName());
        request.setGroupId(importRequest.getGroupId());
        request.setScript(behaviorScript.getContent());
        request.setVariables(behaviorScript.getVariables());
        nodeLibraryService.create(request);
    }
}
