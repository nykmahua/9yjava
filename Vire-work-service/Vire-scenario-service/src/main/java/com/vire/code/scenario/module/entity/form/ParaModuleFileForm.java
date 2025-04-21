package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotNull;

/**
 * @author liaojc
 * @date 2024/4/11 17:45
 */
public class ParaModuleFileForm {
    @NotNull(message = "id不能为空")
    @ApiModelProperty(value = "主键id")
    private Long id;
    @ApiModelProperty(value = "图片")
    private String image;
    @ApiModelProperty(value = "2d")
    private String resources2d;
    @ApiModelProperty(value = "3d")
    private String resources3d;


    public Long getId() {
        return id;
    }

    public ParaModuleFileForm setId(Long id) {
        this.id = id;
        return this;
    }

    public String getImage() {
        return image;
    }

    public ParaModuleFileForm setImage(String image) {
        this.image = image;
        return this;
    }

    public String getResources2d() {
        return resources2d;
    }

    public ParaModuleFileForm setResources2d(String resources2d) {
        this.resources2d = resources2d;
        return this;
    }

    public String getResources3d() {
        return resources3d;
    }

    public ParaModuleFileForm setResources3d(String resources3d) {
        this.resources3d = resources3d;
        return this;
    }
}
