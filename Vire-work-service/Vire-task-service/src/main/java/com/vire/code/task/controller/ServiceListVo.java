package com.vire.code.task.controller;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author limeijin@vire.cn
 * @since 2025/2/18 9:33
 */
@Data
public class ServiceListVo {
    @ApiModelProperty("服务名称")
    private String serviceName;
    @ApiModelProperty("服务中文名称")
    private String serviceNameZh;
    @ApiModelProperty("主机名")
    private String host;
    @ApiModelProperty("端口")
    private int port;
    @ApiModelProperty("uri")
    private String uri;
    @ApiModelProperty("健康状态")
    private Boolean healthy;
}
