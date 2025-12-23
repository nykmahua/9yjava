package com.vire.code.scenario.core.entity.form.scenario.chain;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/4 14:51
 */
@Data
public class ScenarioCommandChainEditForm {
    @Valid
    private List<CommanderChain> relationList = new ArrayList<>();

    @Data
    @ApiModel("ScenarioCommandChainEditForm-CommanderChain")
    public static class CommanderChain {
        @JsonAlias("chainName")
        @JsonProperty("ChainName")
        private String chainName;
        @JsonAlias("platform")
        @JsonProperty("PlatForm")
        private String platform;
        @JsonAlias("commander")
        @JsonProperty("Commander")
        private String commander;
        @JsonProperty("operator")
        private String operator;
    }

    @NotNull(message = "想定ID不能为空")
    private Long scenarioId;
}
