package com.vire.code.scenario.core.entity.vo.scenario.platform;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.base.entity.vo.ParameterVO;
import com.vire.code.scenario.core.entity.vo.scenario.component.ScenarioPlatformComponentParamVO;
import com.vire.code.scenario.core.entity.vo.scenario.route.ScenarioRoutePlanVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 平台基础信息 VO 实体类
 * </p>
 *
 * @author vire
 * @since 2024-05-15 10:55:00
 */
@Data
@ApiModel(value = "想定平台基础信息VO对象", description = "想定平台基础信息")
public class ScenarioPlatformVO {

    /**
     * 平台 ID
     */
    @ApiModelProperty(value = "平台ID")
    private Long id;


    /**
     * 海拔
     */
    @ApiModelProperty("海拔")
    private String altitude;

    /**
     * 高度参照
     */
    @ApiModelProperty("高度参照")
    private String altitudeReference;

    /**
     * 纬度
     */
    @ApiModelProperty("纬度")
    private BigDecimal latitude;

    /**
     * 经度
     */
    @ApiModelProperty("经度")
    private BigDecimal longitude;

    /**
     * 平台名称
     */
    @ApiModelProperty("平台名称")
    private String name;

    /**
     * 平台类型
     */
    @ApiModelProperty("平台类型")
    private String platType;

    /**
     * 朝向
     */
    @ApiModelProperty("朝向")
    private String heading;

    /**
     * 朝向
     */
    @ApiModelProperty("朝向")
    private Double headingDeg;

    /**
     * 俯仰角
     */
    @ApiModelProperty("俯仰角")
    private String pitch;

    /**
     * 俯仰角
     */
    @ApiModelProperty("俯仰角")
    private Double pitchDeg;

    /**
     * 翻滚角
     */
    @ApiModelProperty("翻滚角")
    private String roll;

    /**
     * 翻滚角
     */
    @ApiModelProperty("翻滚角")
    private Double rollDeg;

    /**
     * 阵营
     */
    @ApiModelProperty("阵营")
    private String side;

    /**
     * icon图标
     */
    @ApiModelProperty("icon图标")
    private String icon;

    /**
     * 损伤因子
     */
    @ApiModelProperty("损伤因子")
    @JsonAlias(value = "initial_damage_factor")
    private String initialDamageFactor;

    /**
     * 燃油容量
     */
    @ApiModelProperty("燃油容量")
    private String maximumQuantity;

    /**
     * 初始燃油量
     */
    @ApiModelProperty("初始燃油量")
    @JsonAlias("initial_quantity")
    private String initialQuantity;

    /**
     * 路径
     */
    @ApiModelProperty("路径")
    private ScenarioRoutePlanVO route = new ScenarioRoutePlanVO();

    /**
     * 路径
     */
    @ApiModelProperty("区域列表")
    private List<JsonNode> zoneList;


    /*---------补充信息-----------*/
    @ApiModelProperty("分类,海陆空天地")
    private String spatialDomain;

    /**
     * 元数据阵营
     */
    @ApiModelProperty("元数据阵营")
    private String metaSide;

    /**
     * 国别
     */
    @ApiModelProperty("国别")
    private String state;

    /**
     * 军标
     */
    @ApiModelProperty(value = "军标")
    private String symbol;

    /**
     * 图片资源
     */
    @ApiModelProperty(value = "图片资源ID")
    private Long imageResourceId;

    /**
     * 三维模型ID
     */
    @ApiModelProperty(value = "三维模型ID")
    private Long threeResourceId;

    /**
     * 调整角度
     */
    @ApiModelProperty(value = "调整角度")
    private Integer adjustAngle;

    @ApiModelProperty(value = "平台参数列表")
    private List<ScenarioPlatformParamVO> parameters;

    /**
     * 组件
     */
    @ApiModelProperty("组件")
    private List<ComponentListVO> components = new ArrayList<>();

    @Data
    @ApiModel("PlatformVo-ComponentListVo")
    public static class ComponentListVO {

        @ApiModelProperty(value = "组件ID")
        private Long id;

        @ApiModelProperty(value = "组件名称")
        private String name;

        @ApiModelProperty(value = "组件类型")
        private String type;

        @ApiModelProperty(value = "参数列表")
        private List<ScenarioPlatformComponentParamVO> parameters;
    }

    public String getSide() {
        return StringUtils.isEmpty(side) ? "" : side;
    }
}
