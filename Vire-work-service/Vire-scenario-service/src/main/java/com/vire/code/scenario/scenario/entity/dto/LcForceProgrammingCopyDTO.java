package com.vire.code.scenario.scenario.entity.dto;

import lombok.Data;

import java.util.List;

@Data
public class LcForceProgrammingCopyDTO {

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

    private String infrastructure;

    private String shapeJson;

    private String cameraInfo;

    private List<LcForceAttributeDTO> attributeList;

    private List<LcForceProgrammingListDTO> children;

}
