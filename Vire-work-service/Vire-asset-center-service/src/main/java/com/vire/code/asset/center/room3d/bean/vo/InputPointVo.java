package com.vire.code.asset.center.room3d.bean.vo;


import com.vire.code.asset.center.room3d.bean.Point;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

@Setter
@Getter
public class InputPointVo implements Serializable {
    //坐标点
    @ApiModelProperty("坐标点")
    private List<Point> inputPoint;
    //高度
    @ApiModelProperty("高度，如果需要建三维模型要传单位是米")
    private Double height;
    //圆半径
    @ApiModelProperty("圆半径，如果传入的是一个点，则需要传入半径，单位米，不传默认是200KM")
    private Double radius;
}
