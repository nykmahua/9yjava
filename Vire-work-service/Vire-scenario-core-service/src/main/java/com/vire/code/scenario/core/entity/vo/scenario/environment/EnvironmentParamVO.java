package com.vire.code.scenario.core.entity.vo.scenario.environment;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/19 11:52
 */
@Data
public class EnvironmentParamVO {
    @ApiModelProperty(value = "云层范围",example = "3 m 4 m")
    private String cloudAltitudeLimits;

    @ApiModelProperty(value = "含水密度",example = "5 kg/m^3")
    private String cloudWaterDensity;

    @ApiModelProperty(value ="植被类型",example = "3 m 4 m", notes = "土地-general  城镇-urban  农业-agricultural  " +
            "牧场(草)-rangeland_herbaceous  牧场(灌木)-rangeland_shrub  森林(落叶)-forest-deciduous\n" +
            "森林(针叶)-forest_coniferous  森林(混合)-forest_mixed  森林(皆伐)-forest_clear_cut  " +
            "湿地(有森林)-wetland-forested  瘠地-barren  水系-water")
    private String landCover;

    @ApiModelProperty(value = "地面",example = "hummocky",notes = "平坦-level  倾斜-inclined  起伏不平-undulating  丘陵-rolling  绵延起伏-hummocky  山脊-ridged  适度陡峭-moderately_steep  陡峭")
    private String landFormation;

    @ApiModelProperty(value = "降雨高度",example = "6 m")
    private String rainAltitudeLimit;

    @ApiModelProperty(value = "降雨速度",example =  "7 m/s")
    private String rainRate;

    @ApiModelProperty(value = " 海况，0-6级",example = "3")
    private String seaState;

    @ApiModelProperty(value = "风向",example = "2 deg")
    private String windDirection;

    @ApiModelProperty(value = "风速",example = "1 m/s")
    private String windSpeed;

    @ApiModelProperty(value = "能见度")
    private String fogVisibility;

    @ApiModelProperty(value = "浓度")
    private String fogDensity;
}
