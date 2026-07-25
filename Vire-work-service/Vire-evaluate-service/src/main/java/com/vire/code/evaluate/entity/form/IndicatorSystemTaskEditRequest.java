package com.vire.code.evaluate.entity.form;


import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * 教员评估任务表修改请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-07-23 17:48:45
 */
@Data
@ApiModel(value = "IndicatorSystemTaskEditRequest", description = "教员评估任务表修改请求")
public class IndicatorSystemTaskEditRequest {

    @ApiModelProperty(value = "主键ID", required = false)
    private Long id;

    @ApiModelProperty(value = "评估方案名称", required = false)
    private String name;

    @ApiModelProperty(value = "创建时间", required = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "评估模板ID", required = false)
    private Integer systemId;

    @ApiModelProperty(value = "训练记录ID", required = false)
    private Long recordId;

    @ApiModelProperty(value = "0=未执行 1=已执行", required = false)
    private Integer state;

    @ApiModelProperty(value = "评分", required = false)
    private Double score;

    /**
     * 评估任务ID
     */
    @ApiModelProperty("评估任务ID")
    private Integer infoId;

}
