package com.vire.code.scenario.core.entity.form.scenario.chain;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/4 14:51
 */
@Data
public class ChainCommanderEditForm {
    @ApiModelProperty(value = "想定编辑id", required = true)
    @NotBlank(message = "想定编辑id不能为空")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;
    @Valid
    private List<CommanderChain> relationList = new ArrayList<>();

    @Data
    @ApiModel("ModifyCommanderChainPara-CommanderChain")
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

    private Long scenarioId;

    private String localPath;
}
