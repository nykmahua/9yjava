package com.vire.code.scenario.core.entity.form.scenario.chain;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;


@Data
public class ScenarioCommandChainEditForm {

    @Valid
    private List<CommanderChain> relationList = new ArrayList<>();

    @Data
    @ApiModel("ScenarioCommandChainEditForm-CommanderChain")
    public static class CommanderChain {

        @ApiModelProperty(value = "指挥官")
        private Long commander;

        @ApiModelProperty(value = "平台ID")
        @NotNull(message = "平台ID不能为空")
        private Long platformId;
    }

    @ApiModelProperty(value = "想定ID")
    @NotNull(message = "想定ID不能为空")
    private Long scenarioId;

    @ApiModelProperty(value = "指挥链ID")
    @NotNull(message = "指挥链ID不能为空")
    private Long commandChainId;
}
