package com.vire.code.scenario.core.entity.form.common.general;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class GeneralBusinessNameForm {

    @ApiModelProperty(value = "业务ID")
    private Long businessId;

    @ApiModelProperty(value = "业务名称")
    private String businessName;

    @ApiModelProperty(value = "版本ID")
    private Long versionId;
}
