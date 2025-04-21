package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/19 15:06
 */
@Data
public class SetPlatOrTypeAttrPara {
    @ApiModelProperty(value = "想定编辑id",required = true)
    @NotBlank(message = "scenarioEditId不能为空")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;

    @ApiModelProperty("平台名称")
    private String platName;

    @ApiModelProperty("平台类型名称")
    private String platTypeName;

    @ApiModelProperty(value = "参数名称",required = true)
    private String paraName;

    @ApiModelProperty(value = "参数值",required = true)
    private String paraValue;

}
