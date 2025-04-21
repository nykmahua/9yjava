package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/31 9:43
 */
@Data
public class DeleteCommDevicePara {
    @NotBlank(message = "想定编辑id不能为空")
    @ApiModelProperty(value = "编辑id", required = true)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;

    @NotBlank(message = "平台名称不能为空")
    @ApiModelProperty(value = "平台名称")
    private String platName;

    @NotBlank(message = "通信设备名称不能为空")
    @ApiModelProperty(value = "通信设备名称")
    private String commName;

    @NotBlank(message = "所属网络名称不能为空")
    @ApiModelProperty(value = "所属网络名称")
    private String network;

}
