package com.vire.code.scenario.module.entity.dto;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;

import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/24 15:53
 */
@Data
public class ComponentInfo {

    private ParaModuleInfo paraModule;

    private List<ModuleParameterInfo> moduleParameters;

    private JsonNode behaviorTree;

    /**
     * 是否原生类型
     */
    private Boolean nativeComponent;

    private Boolean integration;

    private List<ComponentInfo> receivers;

    private List<ComponentInfo> transmitters;

}
