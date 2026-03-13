package com.vire.code.behavior.service.v2;

public interface IGenerateBehaviorScriptService {

    /**
     * 预览脚本
     * @param behaviorId 行为 ID
     * @return 脚本
     */
    String previewScript(Long behaviorId);
}
