/*
 * *************************************************************************
 * *************************************************************************
 * *******************   Copyright (c) 2003 - 2026         *****************
 * *******************      by VIRE Technologies.          *****************
 * *******************       All Rights Reserved           *****************
 * *************************************************************************
 * *************************************************************************
 *
 *  If any question, please write to VIRE Technologies for
 *  more information:
 * 			Techart Plaza, A16, No.30 XueYuan Road,
 * 			Haidian District Beijing 100083,
 * 			P.R. China
 *
 *  For more, please visit company website: www.vire.cn
 * *************************************************************************
 */

package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class RadarJammerStrengthCalRequest {

    @ApiModelProperty(value = "采样区域类型", required = true, allowableValues = "RECTANGLE")
    private Type type;

    @ApiModelProperty(value = "想定编辑ID", required = true)
    @NotBlank
    private String scenarioEditId;

    @ApiModelProperty(value = "平台名称")
    private String platformName;

    @ApiModelProperty(value = "平台位置")
    private LatLonAlt platformPosition;

    @ApiModelProperty(value = "组件名称")
    private String partName;

    @ApiModelProperty(value = "组件类型")
    private String typeName;

    @ApiModelProperty(value = "雷达散射截面积")
    private double rcs;

    @ApiModelProperty(value = "最低功率")
    private double minPower;

    @ApiModelProperty(value = "采样间隔(米)")
    private double resolution;

    @ApiModelProperty(value = "矩形采样区域")
    private Rectangle rectangle;

    public enum Type {
        RECTANGLE,
        CIRCLE
    }

    @Data
    public static class LatLonAlt {

        @ApiModelProperty(value = "纬度")
        private double lat;

        @ApiModelProperty(value = "经度")
        private double lon;

        @ApiModelProperty(value = "高度")
        private double alt;

    }

    @Data
    public static class Rectangle {

        @ApiModelProperty(value = "左上角经纬度")
        private LatLonAlt leftTop;

        @ApiModelProperty(value = "右上角经纬度")
        private LatLonAlt rightTop;

        @ApiModelProperty(value = "右下角经纬度")
        private LatLonAlt rightBottom;

        @ApiModelProperty(value = "左下角经纬度")
        private LatLonAlt leftBottom;

    }

}
