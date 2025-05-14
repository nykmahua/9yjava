package com.vire.code.behavior.entity.dto;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/24 15:53
 */
@Data
public class ComponentInfo {

    private ParaModuleInfo paraModule;

    private JsonNode behaviorTree;

}
