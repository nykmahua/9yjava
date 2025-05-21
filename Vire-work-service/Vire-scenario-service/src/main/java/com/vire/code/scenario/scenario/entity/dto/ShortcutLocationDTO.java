package com.vire.code.scenario.scenario.entity.dto;

import lombok.Data;

@Data
public class ShortcutLocationDTO {

    private Long id;

    private Long locationId;

    private String name;

    // 111, 222, 222
    private String position;

    private String pitch;
    private String heading;
    private String roll;
    // CRTL + 1
    private String shortcutKey;

    private String lon;

    private String lat;

    private String alt;
}
