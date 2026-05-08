package com.vire.code.behavior.service.v2.impl;

import com.vire.code.base.entity.WSFScript;
import com.vire.code.base.utils.ResponseUtils;
import com.vire.code.behavior.entity.model.v2.BehaviorLibrary;
import com.vire.code.behavior.entity.model.v2.BehaviorNodeLink;
import com.vire.code.behavior.service.v2.IBehaviorNodeLinkService;
import com.vire.code.behavior.service.v2.IGenerateBehaviorScriptService;
import com.vire.code.behavior.utils.BehaviorScriptUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
public class GenerateBehaviorScriptServiceImpl implements IGenerateBehaviorScriptService {

    @Resource
    private BehaviorScriptUtils behaviorScriptUtils;

    @Override
    public List<WSFScript> previewScript(Long behaviorId) {
        return behaviorScriptUtils.previewScript(behaviorId);
    }

    @Override
    public WSFScript previewNodeScript(Long nodeId) {
        return behaviorScriptUtils.previewNodeScript(nodeId);
    }

    @Override
    public void downloadBehavior(Long behaviorId, HttpServletResponse response) throws Exception {
        BehaviorLibrary behaviorLibrary = behaviorScriptUtils.getBehaviorLibrary(behaviorId);
        List<WSFScript> scriptList = behaviorScriptUtils.previewScript(behaviorId);

        // 1.设置响应头
        ResponseUtils.downloadResponseHeader(behaviorLibrary.getBehaviorName() + ".zip",response);
        // 2.递归处理属性结构
        try (ZipOutputStream zos = new ZipOutputStream(response.getOutputStream())) {
            processNode(scriptList,"",zos);
            zos.finish();
        }
    }

    private void processNode(List<WSFScript> nodes, String parentPath, ZipOutputStream zos) throws Exception {
        if (nodes == null || nodes.isEmpty()) {
            return;
        }
        // 按 sort 排序
        nodes.sort((a,b) -> {
            if (a.getSort() == null) return 1;
            if (b.getSort() == null) return -1;
            return a.getSort().compareTo(b.getSort());
        });
        for (WSFScript node : nodes) {
            String currentPath = parentPath + node.getFileName();
            if (Boolean.TRUE.equals(node.getDirectory())) {
                // 目录节点：创建目录 Entry，
                String dirEntryPath = currentPath + "/";
                ZipEntry dirEntry = new ZipEntry(dirEntryPath);
                zos.putNextEntry(dirEntry);
                zos.closeEntry();
                // 递归处理子节点
                processNode(node.getChildren(),dirEntryPath,zos);
            } else {
                // 文件节点：创建文件 Entry
                ZipEntry fileEntry = new ZipEntry(currentPath);
                zos.putNextEntry(fileEntry);
                // 写入脚本内容
                byte[] contentBytes = node.getScript() != null ? node.getScript().getBytes(StandardCharsets.UTF_8) : new byte[0];
                zos.write(contentBytes);
                zos.closeEntry();
            }
        }
    }
}
