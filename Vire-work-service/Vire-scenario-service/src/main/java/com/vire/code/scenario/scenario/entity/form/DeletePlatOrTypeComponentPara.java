package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/5 14:02
 */
@Data
public class DeletePlatOrTypeComponentPara {
    @NotBlank(message = "想定编辑id不能为空")
    private String scenarioEditId;

    @ApiModelProperty("平台名称")
    private String platName;
    @ApiModelProperty("平台类型名称")
    private String platTypeName;
    @ApiModelProperty("组件类型")
    private String componentType;
    @ApiModelProperty("组件名称")
    private String componentName;
}
