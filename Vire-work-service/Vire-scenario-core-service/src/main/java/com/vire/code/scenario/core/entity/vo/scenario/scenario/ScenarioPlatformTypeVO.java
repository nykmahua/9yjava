package com.vire.code.scenario.core.entity.vo.scenario.scenario;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ScenarioPlatformTypeVO {

    private Long id;

    private String adjustAngle;

    private String described;

    private String icon;

    private String imageResourceId;

    private String name;

    private String parentPath;

    private String side;

    private String spatialDomain;

    private String state;

    private String symbol;

    private String threeResourceId;

    private String categoryName;

    private List<ScenarioPlatformTypeVO> children = new ArrayList<>();
}
