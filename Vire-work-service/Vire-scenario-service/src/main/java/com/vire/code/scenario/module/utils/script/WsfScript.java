package com.vire.code.scenario.module.utils.script;

import lombok.Data;

import java.util.Set;

@Data
public class WsfScript {
    private Set<String> includes;
    private String modelName;
    private String name;
    private boolean dir;
    private boolean main;
    private boolean setup;
    private String content;
}
