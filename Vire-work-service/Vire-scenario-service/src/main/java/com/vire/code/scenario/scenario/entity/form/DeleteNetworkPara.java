package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/31 9:39
 */
@Data
public class DeleteNetworkPara {
    @NotBlank(message = "想定编辑id不能为空")
    @ApiModelProperty(value = "编辑id", required = true)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;

    @ApiModelProperty(value = "要删除的网络名称")
    private String network;

    @ApiModelProperty(value = "要删除的网络设备列表")
    @Valid
    private List<DeleteNetworkComm> commList;

    @Data
    @ApiModel("DeleteNetworkPara-DeleteNetworkComm")
    public static class DeleteNetworkComm {
        @NotBlank(message = "平台名称不能为空")
        @ApiModelProperty(value = "平台名称", required = true)
        private String platName;
        @NotBlank(message = "设备名称不能为空")
        @ApiModelProperty(value = "设备名称", required = true)
        private String commName;
    }

}
