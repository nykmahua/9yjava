package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vire.code.base.mybatis.typehandlers.LongListTypeHandler;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 想定实验任务-设计实体类
 * </p>
 *
 * @author hfs@vire.cn
 * @date 2026-01-20 16:05:39
 */
@Data
@TableName(value = "SXD_EXPERIMENT_TASK_DESIGN", autoResultMap = true)
@ApiModel(value = "ExperimentTaskDesign", description = "想定实验任务-设计实体类")
public class ExperimentTaskDesign {

    /**
     * 主键
     */
    @ApiModelProperty("主键")
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 想定ID
     */
    @ApiModelProperty("想定ID")
    @TableField("SCENARIO_ID")
    private Long scenarioId;

    /**
     * 实验设计ID
     */
    @ApiModelProperty("实验设计ID")
    @TableField("EXP_DESIGN_ID")
    private Long expDesignId;

    /**
     * 任务ID
     */
    @ApiModelProperty("任务ID")
    @TableField("TASK_ID")
    private Long taskId;

    /**
     * 仿真运行ID
     */
    @ApiModelProperty("仿真任务ID")
    @TableField(value = "SIM_TASK_IDS", typeHandler = LongListTypeHandler.class)
    private List<Long> simTaskIds;

    /**
     * 指定节点ID
     */
    @ApiModelProperty("指定节点ID")
    @TableField(value = "NODE_IDS", typeHandler = LongListTypeHandler.class)
    private List<Long> nodeIds;

}
