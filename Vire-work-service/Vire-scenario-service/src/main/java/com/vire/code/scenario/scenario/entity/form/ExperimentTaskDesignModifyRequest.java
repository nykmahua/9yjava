package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 想定实验任务-设计修改请求
 * </p>
 *
 * @author hfs@vire.cn
 * @since 2026-01-20 16:05:39
 */
@Data
@ApiModel(value = "ExperimentTaskDesignModifyRequest", description = "想定实验任务-设计修改请求")
public class ExperimentTaskDesignModifyRequest {

    /**
     * 想定ID
     */
    @ApiModelProperty(value = "想定ID", required = false)
    private Long scenarioId;

    /**
     * 实验设计ID
     */
    @ApiModelProperty(value = "实验设计ID", required = false)
    private Long expDesignId;

    /**
     * 任务ID
     */
    @ApiModelProperty(value = "任务ID", required = false)
    private Long taskId;

    /**
     * 指定节点ID
     */
    @ApiModelProperty(value = "指定节点ID", required = false)
    private List<Long> nodeIds;

}
