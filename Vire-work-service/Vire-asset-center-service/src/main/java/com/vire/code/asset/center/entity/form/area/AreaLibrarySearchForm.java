package com.vire.code.asset.center.entity.form.area;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class AreaLibrarySearchForm {

    @ApiModelProperty(value = "区域名称")
    private String areaName;
}
