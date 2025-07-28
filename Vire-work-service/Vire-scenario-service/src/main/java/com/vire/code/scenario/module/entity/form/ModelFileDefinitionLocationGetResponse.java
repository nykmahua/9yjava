package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ModelFileDefinitionLocationGetResponse {

    @ApiModelProperty(value = "范围")
    private Range range;

    @ApiModelProperty(value = "文档位置")
    private String uri;

    @Data
    public static class Position {
        private String character;
        private String line;
    }

    @Data
    public static class Range {
        private Position begin;
        private Position end;
    }


    public static ModelFileDefinitionLocationGetResponse create(
            String uri, int beginLine, int beginCharacter, int endLine, int endCharacter) {

        Position beginP = new Position();
        beginP.setLine(String.valueOf(beginLine));
        beginP.setCharacter(String.valueOf(beginCharacter));

        Position endP = new Position();
        endP.setLine(String.valueOf(endLine));
        endP.setCharacter(String.valueOf(endCharacter));

        Range range = new Range();
        range.setBegin(beginP);
        range.setEnd(endP);

        ModelFileDefinitionLocationGetResponse response = new ModelFileDefinitionLocationGetResponse();
        response.setRange(range);
        response.setUri(uri);

        return response;
    }

}
