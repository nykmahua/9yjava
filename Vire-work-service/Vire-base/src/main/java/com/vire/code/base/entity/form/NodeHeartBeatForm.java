package com.vire.code.base.entity.form;

import cn.hutool.core.lang.UUID;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/12 10:57
 */
@ApiModel(value = "节点心跳包信息")
@Data
public class NodeHeartBeatForm {

    @ApiModelProperty(value = "节点Id")
    private String id;

    @ApiModelProperty(value = "节点状态")
    private Integer status;

    @ApiModelProperty(value = "节点接收的任务类型")
    private Integer type;

    @ApiModelProperty(value = "节点可访问端点")
    private String httpEndpoint;

    @ApiModelProperty(value = "任务的状态")
    private List<TaskHeartBeatInfo> taskInfos;

    @Data
    public static class TaskHeartBeatInfo {
        @ApiModelProperty(value = "任务ID")
        private String id;
        @ApiModelProperty(value = "任务状态")
        private Integer status;
        @ApiModelProperty(value = "任务类型")
        private Integer type;
        @ApiModelProperty(value = "任务进度")
        private Double percent;
        /**
         * 想定名称
         */
        private String scenarioName;
        /**
         * 启动文件
         */
        private String startupFileName;
        private Long scenarioId;

        private Long userId;
    }

    public static void main(String[] args) {
        System.out.println(UUID.fastUUID().toString(true));
    }
}
