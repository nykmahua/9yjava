package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ScenarioMarkdownModifyRequest {

    @ApiModelProperty(value = "markdown内容")
    private String markdown;

}
