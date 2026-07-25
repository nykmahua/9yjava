package com.vire.code.evaluate.entity.model;

import com.baomidou.mybatisplus.annotation.*;

import java.time.LocalDateTime;
import com.vire.code.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 教员评估任务表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-07-23 17:48:45
 */
@Data
@TableName("EE_INDICATOR_SYSTEM_TASK")
@ApiModel(value = "IndicatorSystemTask", description = "教员评估任务表实体类")
public class IndicatorSystemTask {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;


    /**
     * 评估方案名称
     */
    @ApiModelProperty("评估方案名称")
    @TableField("NAME")
    private String name;


    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @TableField(value = "CREATE_TIME", fill = FieldFill.INSERT)
    private LocalDateTime createTime;


    /**
     * 评估模板ID
     */
    @ApiModelProperty("评估模板ID")
    @TableField("SYSTEM_ID")
    private Integer systemId;


    /**
     * 训练记录ID
     */
    @ApiModelProperty("训练记录ID")
    @TableField("RECORD_ID")
    private Long recordId;


    /**
     * 0=未执行 1=已执行
     */
    @ApiModelProperty("0=未执行 1=已执行")
    @TableField("STATE")
    private Integer state;


    /**
     * 评分
     */
    @ApiModelProperty("评分")
    @TableField("SCORE")
    private Double score;

    /**
     * 用户ID
     */
    @ApiModelProperty("用户ID")
    @TableField("USER_ID")
    private Long userId;

    /**
     * 评估任务ID
     */
    @ApiModelProperty("评估任务ID")
    @TableField("INFO_ID")
    private Integer infoId;

}
