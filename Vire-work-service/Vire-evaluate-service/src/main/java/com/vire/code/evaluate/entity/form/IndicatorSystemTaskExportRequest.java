package com.vire.code.evaluate.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
@ApiModel(value = "IndicatorSystemTaskExportRequest", description = "训练评估导出请求")
public class IndicatorSystemTaskExportRequest {

    @NotEmpty(message = "请选择需要导出的评估记录")
    @ApiModelProperty(value = "训练评估任务ID集合", required = true)
    private List<Long> idList;
}
