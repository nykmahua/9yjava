package com.vire.code.scenario.scenario.entity.dto;

import lombok.Data;

import java.util.List;

@Data
public class LcForceModelDetailDTO {

    private Long forceId;

    private String forceName;

    private Long parentId;

    private List<LcForceModelDetailDTO> children;


}
