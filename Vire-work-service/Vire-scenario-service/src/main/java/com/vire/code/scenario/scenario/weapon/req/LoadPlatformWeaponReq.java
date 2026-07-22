package com.vire.code.scenario.scenario.weapon.req;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("想定中平台实体挂载方案的请求参数")
public class LoadPlatformWeaponReq {

    /**
     * 想定ID
     * 关联到想定表，标识该武器属于哪个想定
     */
    @ApiModelProperty(value = "想定ID，必填")
    private String scenarioId;

    /**
     * 平台名称
     * 如：歼-16、轰-6K等
     */
    @ApiModelProperty(value = "平台名称，必填")
    private String platformName;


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


    @ApiModelProperty(value = "挂载的细节")
    private LoadoutSchemeReq loadoutScheme;

}
