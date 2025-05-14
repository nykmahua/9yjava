package com.vire.code.base.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/12 15:20
 */
@Data
@ApiModel(value = "任务结果上报信息")
public class TaskResultNotifyForm {
    @ApiModelProperty(value = "任务ID")
    private String id;
    @ApiModelProperty(value = "任务ID")
    private String taskId;
    @ApiModelProperty(value = "任务类型")
    private Integer type;
    @ApiModelProperty(value = "任务状态")
    private Integer status;
    @ApiModelProperty(value = "任务message")
    private String message;
    @ApiModelProperty(value = "任务结束原因")
    private String reason;
    @ApiModelProperty(value = "nodeId")
    private String nodeId;
    @ApiModelProperty(value = "任务进度")
    private Double percent;

    private Long userId;

    // 人在回路时传入的参数
    // 仿真运行的倍率
    private Integer clockRate;
    // 想定ID
    private Long scenarioId;
    // 想定名称
    private String scenarioName;
    // 想定启动文件名称
    private String startupFileName;

    public String getTaskId() {
        return StringUtils.isNotBlank(id) ? id : taskId;
    }
}
