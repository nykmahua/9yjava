package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/31 9:36
 */
@Data
public class AddNetworkPara {
    @NotBlank(message = "想定编辑id不能为空")
    @ApiModelProperty(value = "编辑id", required = true)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;

    @NotBlank(message = "文件路径不能为空")
    @ApiModelProperty(value = "文件路径", required = true)
    private String filePath;

    @NotBlank(message = "网络名称不能为空")
    @ApiModelProperty(value = "网络名称", required = true)
    private String network;

    @NotBlank(message = "网络类型不能为空")
    @ApiModelProperty(value = "网络类型", required = true)
    private String networkType;
}
