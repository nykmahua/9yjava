package com.vire.code.scenario.scenario.entity.form;

import lombok.Data;

import java.util.List;
import java.util.Set;

/**
 * 兵力编成批量添加平台时的计算参数。
 */
@Data
public class AddPlatformInfoForm {

    private Double longitude;
    private Double latitude;
    private Double altitude;
    private Integer x;
    private Integer y;
    private Integer z;
    private Double heading;
    private Double parentGridSizeMeter;
    private String namePrefix;
    private String side;
    private List<PlatformMultiAddForm.PlatformInfo> infoList;
    private Set<String> platformNames;
    private String platType;
    private Integer nameNumber;

    private Double parentXMeter;
    private Double parentYMeter;
    private Double parentZMeter;
}
