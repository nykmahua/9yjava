package com.vire.code.scenario.module.utils.exchange;

import lombok.Data;

import java.util.List;

@Data
public class PlatformType {
    private Long id;
    private String name;
    private String displayName;
    private String template;
    private Long image;
    @Deprecated
    private String categoryLevel1;
    @Deprecated
    private String categoryLevel2;
    @Deprecated
    private String categoryLevel3;
    private String state;
    private String side;
    private Long model3d;
    private String symbol;
    private String description;
    private String author;
    private Long categoryId;
    private Long parentId;
    private Long templateId;
    private Boolean templateType;
    private List<PlatformTypeParam> params;
    private List<PlatformTypeComponent> components;
}
