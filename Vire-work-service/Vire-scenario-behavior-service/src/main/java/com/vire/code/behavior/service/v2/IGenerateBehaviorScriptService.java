package com.vire.code.behavior.service.v2;

import com.vire.code.base.entity.WSFScript;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

public interface IGenerateBehaviorScriptService {

    /**
     * 预览脚本
     * @param behaviorId 行为 ID
     * @return 脚本
     */
    List<WSFScript> previewScript(Long behaviorId);

    /**
     * 预览节点脚本
     * @param nodeId 节点 ID
     * @return 节点脚本
     */
    WSFScript previewNodeScript(Long nodeId);

    /**
     * 下载行为脚本
     * @param behaviorId 行为 ID
     * @param response 响应
     */
    void downloadBehavior(Long behaviorId, HttpServletResponse response) throws Exception;
}
