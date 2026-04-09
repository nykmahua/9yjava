package com.vire.code.scenario.core.entity.form.scenario.scenario;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class AnalysisDIFYRequestForm {

    @ApiModelProperty(value = "请求信息")
    @NotBlank(message = "消息不能为空")
    private String query;
}
