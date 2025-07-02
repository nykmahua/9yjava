package com.vire.code.scenario.scenario.entity.dto;

import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;

@Data
public class LcForceScenarioListDTO {

    private Long forceId;

    @NotBlank(message = "编组不能为空")
    @Length(max = 100, message = "名称长度限制为100个字符")
    private String forceName;

    private String formation;

    private Long parentId;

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

    private String scenarioId;

    private String scenarioEditId;

}
