package com.vire.code.asset.center.entity.form.route;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class RouteLibrarySearchForm {

    @ApiModelProperty(value = "路径名称")
    private String routeName;
}
