package com.vire.code.scenario.module.utils.exchange;

import lombok.Data;

@Data
public class PlatformTypeCategory {
    private Long id;
    private String name;
    private String icon;
    private boolean visible;
    private Long parentId;
}
