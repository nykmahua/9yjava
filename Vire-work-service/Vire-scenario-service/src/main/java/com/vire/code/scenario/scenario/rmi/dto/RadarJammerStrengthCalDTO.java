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

package com.vire.code.scenario.scenario.rmi.dto;

import lombok.Data;

import java.util.List;

@Data
public class RadarJammerStrengthCalDTO {

    // 采样点
    private List<Sample> samples;

    // 平台名称
    private String platformName;

    // 组件名称
    private String partName;

    // 组件类型
    private String typeName;

    // rcs
    private double rcs;

    // 最小功率
    private double minPower;

    @Data
    public static class Sample {

        private double[] pos;

        private double[] terrain;

    }

}
