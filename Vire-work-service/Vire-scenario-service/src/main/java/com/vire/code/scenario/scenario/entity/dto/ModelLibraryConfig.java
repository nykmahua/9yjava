package com.vire.code.scenario.scenario.entity.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class ModelLibraryConfig {

    private ParamConfig paramConfig;

    private FormationConfig formationConfig;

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

    @Data
    public static class FormationConfig {

        private List<Formation> formations;

        @Data
        public static class Formation {
            private String name;
            private List<Model> models;
            private double metersPerCell;
        }

        @Data
        public static class Model {
            private Long id;
            private String name;
            private String type;
            private Position position;
        }

        @Data
        public static class Position {
            private double x;
            private double y;
        }
    }

}
