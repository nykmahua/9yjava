package com.vire.code.scenario.scenario.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonRawValue;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author limeijin@vire.cn
 * @since 2025/2/17 13:45
 */
@Data
public class EditorServerInstanceVo {
    @ApiModelProperty(value = "实例id")
    private String instanceId;
    @ApiModelProperty(value = "拥有服务 host:port")
    private String owner;
    @ApiModelProperty(value = "服务启动时间")
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss")
    private LocalDateTime startTime;
    @ApiModelProperty(value = "服务结束时间")
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss")
    private LocalDateTime endTime;
    @ApiModelProperty(value = "服务用户id")
    private Long userId;
    @ApiModelProperty(value = "服务用户名称")
    private String userName;
    @ApiModelProperty(value = "存活状态")
    private Integer alive;
    @ApiModelProperty(value = "加载的插件列表")
    @JsonRawValue
    private String loadedPlugins;
}
