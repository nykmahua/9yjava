package com.vire.code.behavior.utils;

import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.utils.DSLBlock;
import com.vire.code.behavior.entity.model.v2.BehaviorLibrary;
import com.vire.code.behavior.service.v2.IBehaviorLibraryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 行为脚本生成工具类
 */
@Slf4j
@Component
public class BehaviorScriptUtils {

    private final IBehaviorLibraryService behaviorLibraryService;

    public BehaviorScriptUtils(IBehaviorLibraryService behaviorLibraryService) {
        this.behaviorLibraryService = behaviorLibraryService;
    }

    public String previewScript(Long behaviorId) {
        BehaviorLibrary behaviorLibrary = behaviorLibraryService.validateExist(behaviorId);
        return buildBehaviorScript(behaviorLibrary.getBehaviorName());
    }

    private String buildBehaviorScript(String behaviorName) {
        DSLBlock block = new DSLBlock();
        block.setName("processor " + behaviorName + CommonConstants.SPACE + "WSF_SCRIPT_PROCESSOR");

        DSLBlock treeBlock = new DSLBlock();
        treeBlock.setName("advanced_behavior_tree");
        block.addSubBlock(treeBlock);
        return block.format(0);
    }
}
