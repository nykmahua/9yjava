package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/5 14:21
 */
@Data
public class EditBehaviorNodeScriptPara {

    @ApiModelProperty(value = "想定编辑id", required = true)
    @NotBlank(message = "想定编辑id不能为空")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;
    @ApiModelProperty("节点名称")
    private String nodeName;
    @ApiModelProperty("平台名称")
    private String platName;
    @ApiModelProperty("处理器名称")
    private String procName;

    @ApiModelProperty("编辑参数")
    @Valid
    private List<Param> modifiedParam;

    @Data
    @ApiModel("EditBehaviorNodeScriptPara-Param")
    public static class Param {
        @ApiModelProperty("参数名称")
        @NotBlank(message = "参数名称不能为空")
        private String paraName;
        @ApiModelProperty("参数值")
        @NotNull(message = "参数值不能为null")
        private String value;
        @ApiModelProperty("参数类型")
        @NotNull(message = "参数类型不能为null")
        private String varType;

    }

}
