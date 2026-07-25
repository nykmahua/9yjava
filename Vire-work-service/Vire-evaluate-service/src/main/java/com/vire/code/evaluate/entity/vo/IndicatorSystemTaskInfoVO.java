package com.vire.code.evaluate.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;



import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * 教员评估任务表InfoVO类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-07-23 17:48:45
 */
@Data
@ApiModel(value = "IndicatorSystemTaskInfoVO", description = "教员评估任务表InfoVO")
public class IndicatorSystemTaskInfoVO {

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

}
