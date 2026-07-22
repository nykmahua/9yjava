// MainWeapon.java
package com.vire.code.scenario.scenario.weapon.req;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vire.code.scenario.scenario.weapon.entity.LoadoutScheme;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 主武器实体类
 * 在想定+平台下唯一确定一个主武器
 */
@Data
@ApiModel(value = "主武器实请求参数")
public class LibraryLoadPlatformWeaponReq {

    /**
     * 模型库名称
     */
    @ApiModelProperty(value = "模型库名称，必填", required = true)
    private String libraryName;

    /**
     * 模型库id
     */
    @ApiModelProperty(value = "模型库id，必填", required = true)
    private String libraryId;

    /**
     * 平台模型id
     */
    @ApiModelProperty(value = "平台模型id，必填", required = true)
    private String platformModelId;

    /**
     *顶级节点id:9=平台模型,12平台组件模型,10=实体模型
     */
    @ApiModelProperty(value = "顶级节点id:9=平台模型,12平台组件模型,10=实体模型，必填", required = true)
    private String topId;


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



    @ApiModelProperty(value = "挂载的细节")
    private LoadoutSchemeReq loadoutScheme;

}