package com.vire.code.scenario.scenario.entity.vo;

import lombok.Data;

import java.util.List;

@Data
public class LcForceSearchVo {

    /**
     * 查询条件list
     */
    private List<LcForceSearch> searchList;

    /**
     * 经纬度点位框选区域坐标
     */
    private List<LcForceLonAndLat> lonAndLats;

    /**
     *
     * 关键字
     */
    private String keyword;

    @Data
    public static class LcForceSearch {

        /**
         * 字段名
         */
        private String field;

        /**
         * 运算符 AND/OR
         */
        private String operator;

        /**
         * 字段值
         */
        private List<String> values;

        /**
         * 字段名前缀
         */
        private String startWith;

    }

    @Data
    public static class LcForceLonAndLat {

        private String lon;

        private String lat;
    }
}
