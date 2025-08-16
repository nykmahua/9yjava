package com.vire.code.scenario.plugin.util.plugin;

import lombok.Data;

@Data
public class PluginInfo {
    private String id;
    private String name;
    private String author;
    private String version;
    private String description;
    private String changelog;
    private String cover;
    private byte[] coverData;
}