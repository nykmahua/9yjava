package com.vire.code.scenario.scenario.entity.dto;

import lombok.Data;

import java.util.List;

@Data
public class LcForcePlatformQueryDTO {

    private Long id;

    private Long forceId;

    private String forceName;

    private Long parentId;

    private String formation;

    private String platformId;

    private String type;

    private String platformType;

    private String platformName;

    private Long pictureId;

    private String lon;

    private String lat;

    private String alt;

    private Integer platformNum;

    private String resource3dName;

    private String resource3d;

    private String resource3dId;

    private String imageId;

    private String imageName;

    private String scenarioId;

    private String infrastructure;

    private String forceGenId;

    private List<LcForceAttributeDTO> attributeList;

    private List<LcForcePlatformQueryDTO> children;

}
