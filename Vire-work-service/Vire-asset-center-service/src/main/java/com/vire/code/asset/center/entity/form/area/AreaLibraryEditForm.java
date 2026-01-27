package com.vire.code.asset.center.entity.form.area;

import com.vire.code.base.entity.Point;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
public class AreaLibraryEditForm {

    @ApiModelProperty(value = "ID",required = true)
    @NotNull(message = "ID不能为空")
    private Long id;

    @ApiModelProperty(value = "区域类型",required = true)
    private String zoneType;

    @ApiModelProperty(value = "中心经度")
    private String positionLon;

    @ApiModelProperty(value = "中心纬度")
    private String positionLat;

    @ApiModelProperty(value = "最小半径")
    private String minimumRadius;

    @ApiModelProperty(value = "最大半径")
    private String maximumRadius;

    @ApiModelProperty(value = "起始角度")
    private String startAngle;

    @ApiModelProperty(value = "终止角度")
    private String stopAngle;

    @ApiModelProperty(value = "横轴长度")
    private String lateralAxis;

    @ApiModelProperty(value = "纵轴长度")
    private String longitudinalAxis;

    @ApiModelProperty(value = "最小高度")
    private String minimumAltitude;

    @ApiModelProperty(value = "最大高度")
    private String maximumAltitude;

    @ApiModelProperty(value = "方位角")
    private String heading;

    @ApiModelProperty(value = "填充颜色",required = true)
    private String fillColor;

    @ApiModelProperty(value = "边界颜色",required = true)
    private String lineColor;

    @ApiModelProperty(value = "边界点")
    private List<Point> pointLists;

}
