package com.vire.code.scenario.scenario.entity.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class ModelLibraryConfig {

    private ParamConfig paramConfig;

    @Data
    public static class ParamConfig {

        private Map<String, List<Param>> paramMap;

        @Data
        public static class Param {
            private String type;
            private String level;
            private boolean visible;
        }
    }

}
