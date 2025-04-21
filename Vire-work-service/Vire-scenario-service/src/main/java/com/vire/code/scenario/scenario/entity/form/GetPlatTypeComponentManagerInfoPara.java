package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/18 11:02
 */
@Data
public class GetPlatTypeComponentManagerInfoPara {
    @ApiModelProperty(value = "想定编辑id", required = true)
    @NotBlank(message = "想定编辑id不能为空")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;
    @ApiModelProperty(value = "平台类型名称",required = true)
    @NotBlank(message = "平台类型名称不能为空")
    private String platTypeName;

}
