package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 想定实验任务实体类
 * </p>
 *
 * @author hfs@vire.cn
 * @date 2026-01-20 10:59:18
 */
@Data
@TableName("SXD_EXPERIMENT_TASK")
@ApiModel(value = "ExperimentTask", description = "想定实验任务实体类")
public class ExperimentTask {

    /**
     * 主键
     */
    @ApiModelProperty("主键")
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 名称
     */
    @ApiModelProperty("名称")
    @TableField("NAME")
    private String name;

    /**
     * 描述
     */
    @ApiModelProperty("描述")
    @TableField("DESCRIPTION")
    private String description;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    @TableField(value = "UPDATED_TIME", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    /**
     * 创建者
     */
    @ApiModelProperty("创建者")
    @TableField(value = "CREATED_BY", fill = FieldFill.INSERT)
    private Long createdBy;

    /**
     * 更新者
     */
    @ApiModelProperty("更新者")
    @TableField(value = "UPDATED_BY", fill = FieldFill.INSERT_UPDATE)
    private Long updatedBy;

}
