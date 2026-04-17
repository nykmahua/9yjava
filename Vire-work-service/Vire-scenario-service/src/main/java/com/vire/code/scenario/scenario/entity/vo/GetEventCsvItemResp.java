package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class GetEventCsvItemResp {

    @ApiModelProperty(value = "输出格式(evt: 输出evt, csv: 输出csv, both: 全输出, none: 不输出")
    private String output;

}
