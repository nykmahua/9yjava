package com.vire.code.scenario.core.entity.vo.scenario.platform;

import com.vire.code.scenario.core.entity.vo.scenario.route.ScenarioRoutePlanVO;
import com.vire.code.scenario.core.entity.vo.scenario.area.ScenarioAreaPlanVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 平台详情 VO
 */

@Data
public class ScenarioPlatformInfoVO {

    @ApiModelProperty(value = "平台ID")
    private Long id;

    @ApiModelProperty(value = "高度")
    private String altitude;

    @ApiModelProperty(value = "高度参考")
    private String altitudeReference;

    @ApiModelProperty(value = "偏航角")
    private String heading;

    @ApiModelProperty(value = "图标")
    private String icon;

    @ApiModelProperty(value = "经度")
    private BigDecimal latitude;

    @ApiModelProperty(value = "纬度")
    private BigDecimal longitude;

    @ApiModelProperty(value = "平台名称")
    private String platformName;

    @ApiModelProperty(value = "俯仰角")
    private String pitch;

    @ApiModelProperty(value = "滚转角")
    private String roll;

    @ApiModelProperty(value = "阵营")
    private String side;

    @ApiModelProperty(value = "平台类型")
    private String platformType;

    @ApiModelProperty(value = "3D资源ID")
    private Long threeResourceId;

    @ApiModelProperty(value = "组件")
    private List<Component> components;

    @ApiModelProperty(value = "路径规划")
    private ScenarioRoutePlanVO route;

    @ApiModelProperty(value = "区域规划")
    private List<ScenarioAreaPlanVO> zoneList;

    @Data
    public static class Component {

        @ApiModelProperty(value = "组件ID")
        private Long id;

        @ApiModelProperty(value = "组件名称")
        private String name;

        @ApiModelProperty(value = "组件类型")
        private String type;
    }



}
