package com.vire.code.scenario.module.entity.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/24 15:53
 */
@Data
public class ParaModuleInfo {

    private String packageModule;

    // 阵营
    private String side = "";

    // 三维模型
    private String icon;

    private String moduleType;

    private String module;

    private String state = "";

    private String classification;

    private String type;

    private String sourceFile;

    private String parentType;

    private String parentFile;

    private String groupOrder;

    /**
     * 内部总线
     */
    private List<ComponentLinkInfo> internalLinks = new ArrayList<>();
}
