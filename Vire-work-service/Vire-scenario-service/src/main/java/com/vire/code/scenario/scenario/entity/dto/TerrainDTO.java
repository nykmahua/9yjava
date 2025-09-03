package com.vire.code.scenario.scenario.entity.dto;

import lombok.Data;

import java.util.List;

@Data
public class TerrainDTO {

    private String dirPath;

    private List<PointList> pointList;

    @Data
    public static class PointList{
        private String sw_lat;

        private String sw_lon;

        private String ne_lat;

        private String ne_lon;
    }
}
