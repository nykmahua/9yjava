package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
public class GenDetectStrikeReportRequest {

    @ApiModelProperty(value = "回放ID列表", required = true)
    @NotEmpty(message = "回放ID列表不可为空")
    private List<Long> ids;

    @ApiModelProperty(value = "输出格式", required = true, allowableValues = "docx,pdf")
    private String format;

}
