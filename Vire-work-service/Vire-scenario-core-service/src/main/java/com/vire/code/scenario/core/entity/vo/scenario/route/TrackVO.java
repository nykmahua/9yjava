package com.vire.code.scenario.core.entity.vo.scenario.route;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * <p>
 * 航迹表 VO 实体类
 * </p>
 *
 * @author vire
 * @since 2024-05-11 09:52:09
 */
@Data
@ApiModel(value = "航迹表Vo对象", description = "航迹表")
public class TrackVO {

    /**
     * 名称
     */
    @ApiModelProperty("名称")
    private String trajectoryName;

    /**
     * 经度
     */
    @ApiModelProperty("经度")
    private BigDecimal longitude;

    /**
     * 纬度
     */
    @ApiModelProperty("纬度")
    private BigDecimal latitude;

    /**
     * 高度
     */
    @ApiModelProperty("高度")
    private String height;

    /**
     * 速度
     */
    @ApiModelProperty("速度")
    private String speed;

    /**
     * 高度参考
     */
    @ApiModelProperty(value = "高度参考")
    private String altitudeReference;

    /**
     * 爬升率
     */
    @ApiModelProperty("爬升率")
    private String climbRate;

    /**
     * 俯冲速度
     */
    @ApiModelProperty("俯冲速度")
    private String diveRate;

    /**
     * 线性加速度
     */
    @ApiModelProperty("线性加速度")
    private String linearAcceleration;

    /**
     * 径向加速度
     */
    @ApiModelProperty("径向加速度")
    private String radialAcceleration;

    /**
     * 滚转角
     */
    @ApiModelProperty("滚转角")
    private String rollAngle;

    /**
     * 最大过载
     */
    @ApiModelProperty("最大过载")
    private String maximunOverdrive;

    /**
     * 转弯方式
     */
    @ApiModelProperty("转弯方式")
    private String turnMode;


    /**
     * 航迹结束时状态
     */
    @ApiModelProperty(" 航迹结束时状态")
    private String endOfPath;

    /**
     * 航点切换模式
     */
    @ApiModelProperty("航点切换模式")
    private String switchOnMode;

    @ApiModelProperty("跳转")
    private String skip;
}
