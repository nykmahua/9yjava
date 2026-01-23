package com.vire.code.asset.center.entity.form.area;

import com.vire.code.base.entity.Point;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class AreaLibraryEditForm {

    @ApiModelProperty(value = "ID",required = true)
    @NotNull(message = "ID不能为空")
    private Long id;

    @ApiModelProperty(value = "区域名称")
    private String areaName;

    @ApiModelProperty(value = "填充颜色")
    private String fillColor;

    @ApiModelProperty(value = "边界颜色")
    private String lineColor;

    @ApiModelProperty(value = "边界点")
    private List<Point> pointLists;

}
