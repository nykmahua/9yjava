package com.vire.code.scenario.module.entity.aggregation.origin;

import com.google.common.collect.Lists;
import com.vire.code.scenario.module.entity.model.ModuleParameters;
import com.vire.code.scenario.module.entity.model.OriginModule;
import com.vire.code.utils.BaseUtils;

import java.util.List;

/**
 * 原始模型集合实体
 *
 * @author vire
 * @date 2021/10/8 15:34
 */
public class OriginModuleAggregation extends OriginModule {

    /**
     * 模型基本信息
     */
    private ModuleParameters moduleParameters;

    private List<OriginModuleAggregation> childNode;

    public ModuleParameters getModuleParameters() {
        return moduleParameters;
    }

    public void setModuleParameters(ModuleParameters moduleParameters) {
        this.moduleParameters = moduleParameters;
    }

    public List<OriginModuleAggregation> getChildNode() {
        return childNode;
    }

    public void setChildNode(List<OriginModuleAggregation> childNode) {
        this.childNode = childNode;
    }

    public OriginModuleAggregation addChild(OriginModuleAggregation child) {
        if (BaseUtils.isEmpty(childNode)) {
            this.childNode = Lists.newArrayList();
        }
        this.childNode.add(child);
        return this;
    }
}

