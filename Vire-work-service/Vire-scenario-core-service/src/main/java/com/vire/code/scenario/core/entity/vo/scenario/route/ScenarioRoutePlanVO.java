package com.vire.code.scenario.core.entity.vo.scenario.route;

import com.fasterxml.jackson.annotation.JsonAlias;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;


@Data
@ApiModel(value = "路径Vo", description = "路径Vo")
public class ScenarioRoutePlanVO {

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
    private List<ScenarioRouteWayPointVO> trackList = new ArrayList<>();

}
