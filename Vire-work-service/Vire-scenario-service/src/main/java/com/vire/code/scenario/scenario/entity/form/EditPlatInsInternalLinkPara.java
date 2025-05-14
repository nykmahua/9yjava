package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/30 15:57
 */
@Data
public class EditPlatInsInternalLinkPara {
    @NotBlank(message = "想定编辑id不能为空")
    @ApiModelProperty(value = "编辑id", required = true)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;

    @ApiModelProperty("平台名称")
    private String tgtPlatName;

    @ApiModelProperty("平台类型名称")
    private Boolean isDelete;

    @ApiModelProperty(value = "源组件")
    @Valid
    private Component srcComponent;

    @ApiModelProperty(value = "目标组件")
    @Valid
    private Component tgtComponent;

    @Data
    @ApiModel("EditPlatInsInternalLinkPara-Component")
    public static class Component {
        @ApiModelProperty(value = "组件名", example = "QQ")
        private String compName;
        @ApiModelProperty(value = "组件类型： 传感器 处理器 通信 武器", example = "通信")
        private String compType;
        @ApiModelProperty(value = "源组件的脚本类型名", example = "WSF_COMM_XMTR_RCVR")
        private String compTypeName;
    }

}
