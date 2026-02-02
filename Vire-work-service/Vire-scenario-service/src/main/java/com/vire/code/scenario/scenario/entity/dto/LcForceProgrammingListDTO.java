package com.vire.code.scenario.scenario.entity.dto;

import lombok.Data;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class LcForceProgrammingListDTO {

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

    private String infrastructure;

    private Integer remainNum;

    private String address;

    private String shapeJson;

    private String cameraInfo;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private List<LcForceAttributeDTO> attributeList;

    private List<LcForceProgrammingListDTO> children = new ArrayList<>();

    public void addChild(LcForceProgrammingListDTO child) {
        if (CollectionUtils.isEmpty(children)) {
            children = new ArrayList<>();
        }
        children.add(child);
    }
}
