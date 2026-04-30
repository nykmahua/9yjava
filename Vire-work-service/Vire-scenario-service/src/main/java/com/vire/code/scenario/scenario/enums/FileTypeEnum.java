package com.vire.code.scenario.scenario.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum FileTypeEnum {

    PDF("pdf"),

    ;

    private final String fileType;

    public static boolean isPDF(String fileType) {
        return PDF.getFileType().equals(fileType);
    }
}
