package com.vire.code.behavior.entity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class ActionJsonDTO {
    @JsonProperty("processorName")
    private String processorName;
    @JsonProperty("processorType")
    private String processorType;
    @JsonProperty("nodes")
    private List<Nodes> nodes;

    @Data
    public static class Nodes {
        @JsonProperty("variables")
        private List<Variables> variables;
        @JsonProperty("nodeName")
        private String nodeName;
        @JsonProperty("fileName")
        private String fileName;
        @JsonProperty("nodeChineseName")
        private String nodeChineseName;
        @JsonProperty("minioUrl")
        private String minioUrl;
        @JsonProperty("nodeIndex")
        private Long nodeIndex;
        @JsonProperty("nodeType")
        private Long nodeType;
        @JsonProperty("nodeId")
        private String nodeId;
        @JsonProperty("parentId")
        private String parentId;
        @JsonProperty("order")
        private Long order;
        @JsonProperty("rawContent")
        private String rawContent;
        @JsonProperty("nodeFlag")
        private String nodeFlag;

        @Data
        public static class Variables {
            @JsonProperty("unit")
            private String unit;
            @JsonProperty("min")
            private String min;
            @JsonProperty("max")
            private String max;
            @JsonProperty("label")
            private String label;
            @JsonProperty("type")
            private String type;
            @JsonProperty("list")
            private String list;
            @JsonProperty("declaration")
            private String declaration;
            @JsonProperty("value")
            private String value;
            @JsonProperty("isExtern")
            private String isExtern;
        }
    }




}
