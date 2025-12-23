package com.vire.code.scenario.scenario.entity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/19 11:52
 */
@Data
public class EnvironmentParamDTO {
    @ApiModelProperty(value = "云层范围",example = "3 m 4 m")
    @JsonProperty("cloud_altitude_limits")
    private String cloud_altitude_limits;

    @ApiModelProperty(value = "含水密度",example = "5 kg/m^3")
    @JsonProperty("cloud_water_density")
    private String cloud_water_density;

    @ApiModelProperty(value ="植被类型",example = "3 m 4 m", notes = "土地-general  城镇-urban  农业-agricultural  " +
            "牧场(草)-rangeland_herbaceous  牧场(灌木)-rangeland_shrub  森林(落叶)-forest-deciduous\n" +
            "森林(针叶)-forest_coniferous  森林(混合)-forest_mixed  森林(皆伐)-forest_clear_cut  " +
            "湿地(有森林)-wetland-forested  瘠地-barren  水系-water")
    @JsonProperty("land_cover")
    private String land_cover;

    @ApiModelProperty(value = "地面",example = "hummocky",notes = "平坦-level  倾斜-inclined  起伏不平-undulating  丘陵-rolling  绵延起伏-hummocky  山脊-ridged  适度陡峭-moderately_steep  陡峭")
    @JsonProperty("land_formation")
    private String land_formation;

    @ApiModelProperty(value = "降雨高度",example = "6 m")
    @JsonProperty("rain_altitude_limit")
    private String rain_altitude_limit;

    @ApiModelProperty(value = "降雨速度",example =  "7 m/s")
    @JsonProperty("rain_rate")
    private String rain_rate;

    @ApiModelProperty(value = " 海况，0-6级",example = "3")
    @JsonProperty("sea_state")
    private String sea_state;

    @ApiModelProperty(value = "风向",example = "2 deg")
    @JsonProperty("wind_direction")
    private String wind_direction;

    @ApiModelProperty(value = "风速",example = "1 m/s")
    @JsonProperty("wind_speed")
    private String wind_speed;

    @ApiModelProperty(value = "能见度")
    @JsonProperty("fog_visibility")
    private String fog_visibility;

    @ApiModelProperty(value = "浓度")
    @JsonProperty("fog_density")
    private String fog_density;

    @ApiModelProperty(value = "回访文件Id")
    private Long replayRecordId;

    @ApiModelProperty(value = "蒙特卡洛仿真次数")
    private String mtklfzcs;

    @ApiModelProperty(value = "状态")
    private String status;

    @ApiModelProperty(value = "名称")
    private String name;

    @ApiModelProperty(value = "时间")
    private String actionTime;
}
