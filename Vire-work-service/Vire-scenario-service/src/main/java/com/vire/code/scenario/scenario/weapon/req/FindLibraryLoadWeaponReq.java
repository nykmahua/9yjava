package com.vire.code.scenario.scenario.weapon.req;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "模型库中查询武器类型已挂载的方案")
public class FindLibraryLoadWeaponReq {

    /**
     * 模型库名称
     */
    @ApiModelProperty(value = "模型库名称，必填", required = true)
    private String libraryName;

    /**
     * 模型库版本
     */
    @ApiModelProperty(value = "模型库版本，必填", required = true)
    private String libraryVersion;

    /**
     * 平台类型
     * 如：歼-16、轰-6K等
     */
    @ApiModelProperty(value = "平台类型，必填", required = true)
    private String platformType;

    /**
     * 描述信息
     */
    @ApiModelProperty(value = "描述信息，选填")
    private String description;

}
