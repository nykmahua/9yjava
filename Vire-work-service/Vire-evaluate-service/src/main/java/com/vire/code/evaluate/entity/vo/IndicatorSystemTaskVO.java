package com.vire.code.evaluate.entity.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.vire.code.base.feign.entity.model.WorkoutLog;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 教员评估任务表VO类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-07-23 17:48:45
 */
@Data
@ApiModel(value = "IndicatorSystemTaskVO", description = "教员评估任务表VO类")
public class IndicatorSystemTaskVO {

    /**
     * 主键ID
     */
    @ApiModelProperty("主键ID")
    private Long id;

    /**
     * 评估方案名称
     */
    @ApiModelProperty("评估方案名称")
    private String name;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    /**
     * 评估模板ID
     */
    @ApiModelProperty("评估模板ID")
    private Integer systemId;

    /**
     * 训练记录ID
     */
    @ApiModelProperty("训练记录ID")
    private Long recordId;

    /**
     * 0=未执行 1=已执行
     */
    @ApiModelProperty("0=未执行 1=已执行")
    private Integer state;

    /**
     * 评分
     */
    @ApiModelProperty("评分")
    private Double score;

    @ApiModelProperty("评估模板名称")
    private String systemName;

    @ApiModelProperty("训练记录名称")
    private String recordName;

    @ApiModelProperty("学员")
    private String members;

    /**
     * 评估任务ID
     */
    @ApiModelProperty("评估任务ID")
    private Integer infoId;

    @ApiModelProperty("训练记录")
    private WorkoutLog workoutLog;

}
