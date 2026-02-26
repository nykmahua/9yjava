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

package com.vire.code.evaluate.init.demo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;

import java.util.List;

@Data
public class Metric {

    private String name;

    private Integer level;

    private Integer indicatorType;

    private String operator;

    private DataBinding dataBinding;

    @Data
    public static class DataBinding {
        private List<Binding> bindings;
        private JsonNode graph;
    }

    @Data
    public static class Binding {
        private String argName;
        @JsonProperty("metric_item")
        private String metricItem;
    }

}
