package com.vire.code.scenario.core.enums;

import com.vire.code.base.utils.StrUtils;
import com.vire.code.exception.ServiceException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

@Data
public class EnvironmentEnum {

    /**
     * 地表覆盖
     */
    @Getter
    @AllArgsConstructor
    public enum LandCoverEnum {
        GENERAL("土地","general"),
        URBAN("城镇","urban"),
        AGRICULTURAL("农业","agricultural"),
        RANGELAND_HERBACEOUS("牧场(草)","rangeland_herbaceous"),
        RANGELAND_SHRUB("牧场(灌木)","rangeland_shrub"),
        FOREST_DECIDUOUS("森林(落叶)","forest-deciduous"),
        FOREST_CONIFEROUS("森林(针叶)","forest_coniferous"),
        FOREST_MIXED("森林(混合)","forest_mixed"),
        FOREST_CLEAR_CUT("森林(皆伐)","forest_clear_cut"),
        FOREST_BLOCK_CUT("森林(块伐)","forest_block_cut"),
        WETLAND_FORESTED("湿地(有森林)","wetland-forested"),
        WETLAND_NON_FORESTED("湿地(无森林)","wetland-non_forested"),
        BARREN("瘠地","barren"),
        WATER("水系","water"),
        ;

        private final String description;

        private final String script;

        public static String getScript(String description) {
            if (StrUtils.isBlank(description)) {
                return null;
            }
            for (LandCoverEnum value : values()) {
                if (value.description.equals(description)) {
                    return value.getScript();
                }
            }
            throw new ServiceException("不存在该地表覆盖");
        }
    }

    /**
     * 地形
     */
    @Getter
    @AllArgsConstructor
    public enum LandFormation {

        LEVEL("平坦","level"),
        INCLINED("倾斜","inclined"),
        UNDULATING("起伏不平","undulating"),
        ROLLING("丘陵","rolling"),
        HUMMOCKY("绵延起伏","hummocky"),
        RIDGED("山脊","ridged"),
        MODERATELY_STEEP("适度陡峭","moderately_steep"),
        STEEP("陡峭","steep"),
        BROKEN("崎岖","broken"),
        ;

        private final String description;

        private final String script;

        public static String getScript(String description) {
            if (StrUtils.isBlank(description)) {
                return null;
            }
            for (LandFormation value : values()) {
                if (value.description.equals(description)) {
                    return value.getScript();
                }
            }
            throw new ServiceException("不存在该地形");
        }
    }

    /**
     * 海况
     */
    @Getter
    @AllArgsConstructor
    public enum SeaStateEnum {

        NOT_SEA("无浪","0"),
        SMOOTH_SEA("微浪","1"),
        WAVELET("小浪","2"),
        SLIGHT_SEA("轻浪","3"),
        MODERATE_SEA("中浪","4"),
        BIG_WAVE("大浪","5"),
        SURGE("巨浪","6"),
        ;

        private final String description;

        private final String script;

        public static String getScript(String description) {
            if (StrUtils.isBlank(description)) {
                return null;
            }
            for (SeaStateEnum value : values()) {
                if (value.description.equals(description)) {
                    return value.getScript();
                }
            }
            throw new ServiceException("不存在该海况");
        }

    }
}
