package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/31 17:09
 */
@Data
public class GetPlatInternalLinkPara {
    @NotBlank(message = "想定编辑id不能为空")
    @ApiModelProperty(value = "编辑id", required = true)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;

    @ApiModelProperty(value = "目标平台名", required = true)
    @NotNull(message = "目标平台名不能为空")
    private String tgtPlatName;

    @ApiModelProperty(value = "目标平台是平台类型还是平台实例。 平台类型: true 平台实例: false", required = true)
    @NotNull(message = "isType不能为空")
    private Boolean isType;
}
