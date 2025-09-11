package com.vire.code.scenario.scenario.entity.form;

import lombok.Data;

import java.util.List;

@Data
public class TranslationFormForLc {

    /**
     * 经纬度
     */
    private List<TranslationLonAndLat> translationLonAndLats;

    /**
     * 距离
     */
    private double distance;

    /**
     * 方向角
     */
    private double angle;

    /**
     * 数量
     */
    private int count;

    @Data
    public static class TranslationLonAndLat {
        private double lon;
        private double lat;
    }
}
