package com.vire.code.behavior.service.v2;

public interface IGenerateBehaviorScriptService {

    /**
     * 预览脚本
     * @param behaviorId 行为 ID
     * @return 脚本
     */
    String previewScript(Long behaviorId);

    /**
     * 预览节点脚本
     * @param nodeId 节点 ID
     * @return 节点脚本
     */
    String previewNodeScript(Long nodeId);
}
