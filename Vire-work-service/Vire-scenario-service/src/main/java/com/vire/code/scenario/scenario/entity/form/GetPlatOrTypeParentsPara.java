package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/18 11:07
 */
@Data
public class GetPlatOrTypeParentsPara {
    @ApiModelProperty("想定编辑id")
    @NotBlank(message = "scenarioEditId不能为空")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;

    @ApiModelProperty("平台名称")
    private String platName;

    @ApiModelProperty("平台类型名称")
    private String platTypeName;
}
