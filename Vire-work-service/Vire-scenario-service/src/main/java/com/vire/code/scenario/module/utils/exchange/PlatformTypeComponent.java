package com.vire.code.scenario.module.utils.exchange;

import lombok.Data;

import java.util.List;

@Data
public class PlatformTypeComponent {
    private Long id;
    private Long platTypeId;
    private Long componentId;
    private String name;
    private String displayName;
    private List<PlatformTypeComponentParam> params;
    private List<PlatformTypeComponentInternalLink> platformTypeComponentInternalLinks;
}
