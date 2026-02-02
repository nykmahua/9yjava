package com.vire.code.scenario.scenario.entity.form.force;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ForceProgrammingExportForm {

    @ApiModelProperty(value = "兵力编成ID")
    private List<Long> forceIdList;

    private Boolean flag;

}
