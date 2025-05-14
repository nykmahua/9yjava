package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/31 17:06
 */
@Data
public class EditPlatTypeInternalLinkPara {

    @NotBlank(message = "想定编辑id不能为空")
    @ApiModelProperty(value = "编辑id", required = true)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;

    @ApiModelProperty("平台类型名称")
    private String tgtPlatName;

    @ApiModelProperty("删除链接or添加链接")
    private Boolean isDelete;

    @ApiModelProperty(value = "源组件")
    private Component srcComponent;

    @ApiModelProperty(value = "目标组件")
    @Valid
    private Component tgtComponent;

    @Data
    @ApiModel("EditPlatTypeInternalLinkPara-Component")
    public static class Component {
        @ApiModelProperty(value = "组件名",example = "QQ")
        private String compName;
        @ApiModelProperty(value = "组件类型： 传感器 处理器 通信 武器",example = "通信")
        private String compType;
        @ApiModelProperty(value = "源组件的脚本类型名",example = "WSF_COMM_XMTR_RCVR")
        private String compTypeName;
    }

}
