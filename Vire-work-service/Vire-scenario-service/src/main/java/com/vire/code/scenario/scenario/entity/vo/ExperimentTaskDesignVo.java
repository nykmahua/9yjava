package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 想定实验任务-设计Vo类
 * </p>
 *
 * @author hfs@vire.cn
 * @since 2026-01-20 16:05:39
 */
@Data
@ApiModel(value = "ExperimentTaskDesignVo", description = "想定实验任务设计Vo类")
public class ExperimentTaskDesignVo {

    /**
     * 主键
     */
    @ApiModelProperty("主键")
    private Long id;

    /**
     * 想定ID
     */
    @ApiModelProperty("想定ID")
    private Long scenarioId;

    /**
     * 想定名称
     */
    @ApiModelProperty("想定名称")
    private String scenarioName;

    /**
     * 实验设计ID
     */
    @ApiModelProperty("实验设计ID")
    private Long expDesignId;

    /**
     * 实验设计名称
     */
    @ApiModelProperty("实验设计名称")
    private String expDesignName;

    /**
     * 指定节点ID
     */
    @ApiModelProperty("指定节点ID")
    private List<Long> nodeIds;

    /**
     * 仿真任务节点ID
     */
    @ApiModelProperty("仿真任务节点ID")
    private List<Long> simTaskIds;

}
