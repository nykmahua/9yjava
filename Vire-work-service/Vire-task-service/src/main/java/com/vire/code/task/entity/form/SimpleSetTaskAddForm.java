package com.vire.code.task.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/13 15:36
 */
@Data
public class SimpleSetTaskAddForm {
    @ApiModelProperty(value = "想定ID")
    private Long scenarioId;
    @ApiModelProperty(value = "设计方案ID")
    private Long designId;
}
