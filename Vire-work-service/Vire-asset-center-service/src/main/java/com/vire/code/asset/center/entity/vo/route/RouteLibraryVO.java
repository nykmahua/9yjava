package com.vire.code.asset.center.entity.vo.route;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonAlias;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;


@Data
@ApiModel(value = "路径Vo", description = "路径Vo")
public class RouteLibraryVO {

    @ApiModelProperty(value = "路径规划ID")
    private Long id;

    @ApiModelProperty(value = "平台ID")
    private Long platformId;

    /**
     * 平台名称
     */
    @ApiModelProperty("平台名称")
    @JsonAlias("platform")
    private String platformName = "";

    /**
     * 路线名称
     */
    @ApiModelProperty("路线名称")
    private String routeName = "";

    /**
     * 阵营
     */
    @ApiModelProperty("阵营")
    private String side = "";

    /**
     * 航点列表
     */
    @ApiModelProperty("轨迹点列表")
    private List<RouteLibraryWayPointVO> trackList = new ArrayList<>();

    @ApiModelProperty(value = "起始点")
    private String startPoint;

    @ApiModelProperty(value = "终点")
    private String endPoint;

    @ApiModelProperty(value = "航程距离")
    private BigDecimal flightDistance;

}
