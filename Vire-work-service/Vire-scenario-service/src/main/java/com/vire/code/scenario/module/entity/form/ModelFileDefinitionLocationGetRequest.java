package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

@Data
public class ModelFileDefinitionLocationGetRequest {

    @ApiModelProperty(value = "库ID", required = true)
    private Long libraryId;

    @ApiModelProperty(value = "文档", required = true)
    private TextDocument textDocument;

    @ApiModelProperty(value = "位置", required = true)
    private Position position;

    @Builder
    @Data
    public static class Position {

        @ApiModelProperty(value = "行内偏移，0开始", required = true)
        private int character;

        @ApiModelProperty(value = "列， 0开始", required = true)
        private int line;

    }

    @Data
    public static class TextDocument {

        @ApiModelProperty(value = "文件相对路径", required = true)
        private String uri;

    }

}
