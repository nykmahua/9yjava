package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


@Data
public class ReplayRecordBatchDeleteRequest {

    @ApiModelProperty(value = "ids")
    private List<Long> ids;

}
