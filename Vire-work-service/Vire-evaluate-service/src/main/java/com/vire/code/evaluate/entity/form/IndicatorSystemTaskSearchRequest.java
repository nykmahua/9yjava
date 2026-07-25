package com.vire.code.evaluate.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 教员评估任务表查询请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-07-23 17:48:45
 */
@Data
@ApiModel(value = "IndicatorSystemTaskSearchRequest", description = "教员评估任务表查询请求")
public class IndicatorSystemTaskSearchRequest {

    @ApiModelProperty(value = "关键字")
    private String keyword;
}
