package com.vire.code.asset.center.entity.form.airport;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class AirportLibrarySearchForm {

    @ApiModelProperty(value = "机场名称")
    private String airportName;
}
