package com.vire.code.scenario.module.utils.script;

import lombok.Data;

import java.util.Map;

@Data
public class BaseType {
    private String template;
    private String name;
    private String parent;
    private Map<String, String> params;
}
