package com.vire.code.scenario.plugin.entity.form;

import lombok.Data;

import java.util.List;

@Data
public class PluginArtifactInfoModifyRequest {

    private String name;

    private String author;

    private String description;

    private Long coverFileId;

    private List<String> tags;

}
