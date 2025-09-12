package com.vire.code.scenario.module.entity.dto;

import lombok.Data;

@Data
public class ScriptFile {
    private String dir;
    private String fileName;
    private byte[] content;
}
