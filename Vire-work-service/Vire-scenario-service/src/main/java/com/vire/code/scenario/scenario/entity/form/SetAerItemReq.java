package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class SetAerItemReq {

    @ApiModelProperty(value = "想定编辑id", required = true)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @NotBlank(message = "想定编辑id不能为空")
    private String scenarioEditId;

    @ApiModelProperty(value = "是否启用回放录制")
    private boolean aer;

    private Boolean isMonteCarlo;

}
