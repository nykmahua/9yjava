package com.vire.code.scenario.scenario.entity.vo;

import lombok.Data;

@Data
public class PlatformScriptLocationVO {

    private Range range;

    private String uri;

    @Data
    public static class Range {

        private Location begin;

        private Location end;

    }

    @Data
    public static class Location {

        private String line;

        private String character;
    }
}
