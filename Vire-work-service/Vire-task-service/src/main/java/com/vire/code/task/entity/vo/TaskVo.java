package com.vire.code.task.entity.vo;

import com.vire.code.task.entity.model.Task;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/12 10:47
 */
@Data
@ApiModel(value = "任务")
public class TaskVo extends Task {

    @ApiModelProperty(value = "节点名称")
    private String nodeName;

    @ApiModelProperty(value = "节点唯一ID")
    private String nodeUid;

    @ApiModelProperty(value = "节点访问地址")
    private String nodeHttpEndPoint;

    @ApiModelProperty(value = "用户名")
    private String userName;

    @ApiModelProperty(value = "试验样本批次")
    private String experimentBatchId;

    @ApiModelProperty(value = "试验样本名称")
    private String experimentName;

    @ApiModelProperty(value = "想定名称")
    private String scenarioName;

}
