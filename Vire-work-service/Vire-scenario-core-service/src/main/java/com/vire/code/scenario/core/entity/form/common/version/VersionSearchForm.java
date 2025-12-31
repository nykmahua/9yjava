package com.vire.code.scenario.core.entity.form.common.version;

import com.vire.code.scenario.core.aware.BusinessAware;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class VersionSearchForm implements BusinessAware {

    @ApiModelProperty(value = "业务ID")
    private Long businessId;

    @ApiModelProperty(value = "业务类型")
    private String businessType;
}
