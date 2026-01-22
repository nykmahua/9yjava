package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 想定实验任务Vo类
 * </p>
 *
 * @author hfs@vire.cn
 * @since 2026-01-20 10:59:18
 */
@Data
@ApiModel(value = "ExperimentTaskVo", description = "想定实验任务Vo类")
public class ExperimentTaskVo {

    /**
     * 主键
     */
    @ApiModelProperty("主键")
    private Long id;

    /**
     * 名称
     */
    @ApiModelProperty("名称")
    private String name;

    /**
     * 描述
     */
    @ApiModelProperty("描述")
    private String description;

    /**
     * 仿真任务ID
     */
    @ApiModelProperty("仿真任务ID")
    private List<Long> simTaskIds;

    /**
     * 任务方案
     */
    @ApiModelProperty("任务方案")
    private List<ExperimentTaskDesignVo> designs;

}
