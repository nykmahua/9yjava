package com.vire.code.task.entity.dto;

import lombok.Data;

/**
 * 用于运行仿真运行任务的参数数据
 *
 * @author luohuanran@vire.cn
 * @date 2024/11/12 17:34
 */
@Data
public class TaskSimulationInfo {
    private Long scenarioId;
    private String scenarioName;
    private Long scenarioFileId;
    private String startUpFile;
}
