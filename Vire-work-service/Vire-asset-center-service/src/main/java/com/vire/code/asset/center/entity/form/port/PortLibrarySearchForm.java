package com.vire.code.asset.center.entity.form.port;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PortLibrarySearchForm {

    @ApiModelProperty(value = "港口名称")
    private String portName;
}
