package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author limeijin@vire.cn
 * @since 2025/2/12 8:38
 */
@Data
public class GoToDefinitionsPara {
    @ApiModelProperty(value = "想定编辑id", required = true)
    @NotBlank(message = "想定编辑id不能为空")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;

    @ApiModelProperty(value = "位置", required = true)
    private GoToDefinitionsParaPosition position;
    @ApiModelProperty(value = "文档位置", required = true)
    private GoToDefinitionsParaTextDocument textDocument;

    @Data
    public static class GoToDefinitionsParaPosition {
        @ApiModelProperty(value = "行内偏移，0开始", required = true)
        private int character;
        @ApiModelProperty(value = "列， 0开始", required = true)
        private int line;
    }

    @Data
    public static class GoToDefinitionsParaTextDocument {
        @ApiModelProperty(value = "文件相对路径", required = true)
        private String uri;
    }

}
