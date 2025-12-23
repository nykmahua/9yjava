package com.vire.code.scenario.core.entity.vo;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.vire.code.base.feign.entity.vo.track.TrackVo;
import com.vire.code.scenario.core.entity.vo.scenario.route.TrackVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


@Data
@ApiModel(value = "路径Vo", description = "路径Vo")
public class RouteVO {

    @ApiModelProperty(value = "平台ID")
    private Long platformId;

    /**
     * 平台名称
     */
    @ApiModelProperty("平台名称")
    @JsonAlias("platform")
    private String platformName;

    /**
     * 路线名称
     */
    @ApiModelProperty("路线名称")
    private String routeName;

    /**
     * 阵营
     */
    @ApiModelProperty("阵营")
    private String side;

    /**
     * 轨迹点列表
     */
    @ApiModelProperty("轨迹点列表")
    private List<TrackVO> trackList;

}
