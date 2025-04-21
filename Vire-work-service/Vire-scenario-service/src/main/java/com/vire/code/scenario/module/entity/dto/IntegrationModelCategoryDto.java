package com.vire.code.scenario.module.entity.dto;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/13 10:11
 */
@Data
public class IntegrationModelCategoryDto {
    private Long id;

    private String name;

    private Long parentId;
    private String parentShowPath;

    private Long libraryId;

    private String libraryUniqueId;
    private Long startCommitId;

    private Long currentCategory;

    private Long createdBy;

    private Long updatedBy;

    private String version;

    private String parameterFilePath;
    private String agFilePath;

    private String dllFilePaths;

    // 模型分类对应的原生类名称
    private String type;
    private String json;

    private Map<String, IntegrationModelCategoryDto> childrenMap = new HashMap<>();

    private String category;

    private String showPath;
    private String enginePath;
}
