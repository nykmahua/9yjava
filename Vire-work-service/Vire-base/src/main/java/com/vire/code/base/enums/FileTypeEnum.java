package com.vire.code.base.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum FileTypeEnum {

    FILE("file","文件"),
    FOLDER("folder","文件夹"),

    ;

    private final String fileType;

    private final String fileDescription;
}
