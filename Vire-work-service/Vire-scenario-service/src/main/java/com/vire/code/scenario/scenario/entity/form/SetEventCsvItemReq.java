package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class SetEventCsvItemReq {

    @ApiModelProperty(value = "想定编辑id", required = true)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @NotBlank(message = "想定编辑id不能为空")
    private String scenarioEditId;

    @ApiModelProperty(value = "输出格式(evt: 输出evt, csv: 输出csv, both: 全输出, none: 不输出")
    private String output;

    private Boolean isMonteCarlo;

}
