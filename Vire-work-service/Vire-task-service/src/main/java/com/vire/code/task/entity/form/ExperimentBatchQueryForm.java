package com.vire.code.task.entity.form;

import com.vire.code.base.entity.req.BaseQueryForm;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author luohuanran@vire.cn
 * @date 2025/3/3 16:31
 */
@Data
public class ExperimentBatchQueryForm extends BaseQueryForm {

    @ApiModelProperty(value = "想定ID")
    private Long scenarioId;
}
