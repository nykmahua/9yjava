package com.vire.code.scenario.scenario.entity.vo;

import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/25 16:20
 */
@Data
@ApiModel("平台类型详情Vo")
public class PlatformTypeDetailVo {
    /**
     * 朝向
     */
    @ApiModelProperty("朝向")
    private String heading;

    /**
     * 海拔
     */
    @ApiModelProperty("海拔")
    private String altitude;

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
     * icon图标
     */
    @ApiModelProperty("icon图标")
    private String icon;

    /**
     * 翻滚角
     */
    @ApiModelProperty("翻滚角")
    private String roll;

    /**
     * 俯仰角
     */
    @ApiModelProperty("俯仰角")
    private String pitch;

    /**
     * 速度
     */
    @ApiModelProperty("速度")
    private String speed = "0 m/s";

    /**
     * 阵营
     */
    @ApiModelProperty("阵营")
    private String side;

    /**
     * 组件
     */
    @ApiModelProperty("组件")
    private JsonNode components;

}
