package com.vire.code.task.entity.form;

import com.vire.code.base.entity.req.BaseQueryForm;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "报错日志查询条件")
public class ErrorLogQueryForm extends BaseQueryForm {

    @ApiModelProperty(value = "想定ID")
    private String scenarioId;

    @ApiModelProperty(value = "错误级别")
    private String level;
}
