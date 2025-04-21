package com.vire.code.task.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author limeijin@vire.cn
 * @since 2025/2/21 15:19
 */
@Data
public class ServiceInstanceControlReq {
    @ApiModelProperty(value = "服务名称", required = true)
    @NotBlank(message = "服务名称不能为空")
    private String serviceName;
    @ApiModelProperty(value = "主机")
    private String host;
    @ApiModelProperty("端口")
    private int port;
    @ApiModelProperty("操作")
    private Control control;

    public enum Control {
        STOP,
        START,
        RESTART
    }
}
