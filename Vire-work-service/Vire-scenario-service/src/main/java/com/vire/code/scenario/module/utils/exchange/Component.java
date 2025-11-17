package com.vire.code.scenario.module.utils.exchange;

import lombok.Data;

import java.util.List;

@Data
public class Component {
    private Long id;
    private String name;
    private String template;
    private String type;
    private Long typeId;
    private String description;
    private Long templateId;
    private Boolean templateType;
    private List<ComponentParam> params;
}
