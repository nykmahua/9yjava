// MainWeapon.java
package com.vire.code.scenario.scenario.weapon.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 主武器实体类
 * 在想定+平台下唯一确定一个主武器
 */
@Data
@TableName("LOAD_PLATFORM_WEAPON")
@ApiModel(value = "主武器实请求参数")
public class LoadPlatformWeapon {

    /**
     * 主键ID
     */
    @TableId(value = "ID", type = IdType.AUTO)
    @ApiModelProperty(value = "主键ID，关联时不填")
    private Long id;

    /**
     * 想定ID
     * 关联到想定表，标识该武器属于哪个想定
     */
    @TableField("SCENARIO_ID")
    @ApiModelProperty(value = "想定ID，必填")
    private String scenarioId;

    /**
     * 平台名称
     * 如：歼-16、轰-6K等
     */
    @TableField("PLATFORM_NAME")
    @ApiModelProperty(value = "平台名称，必填")
    private String platformName;


    /**
     * 当前挂载点
     * 该武器当前的挂载点数量
     */
    @TableField("CURRENT_STATIONS")
    @ApiModelProperty(value = "该武器当前的挂载点数量 不填")
    private Integer currentStations;


    /**
     * 描述信息
     */
    @TableField("DESCRIPTION")
    @ApiModelProperty(value = "描述信息，选填")
    private String description;


    /**
     * 主武器使用状态 1-在使用 0-未使用
     */
    @TableField("SCHEME_ID")
    @ApiModelProperty(value = "方案表id，关联已有的方案时只用填写id，其他的参数都不填")
    private String schemeId;


    /**
     * 创建时间
     */
    @TableField(value = "CREATE_TIME")
    @ApiModelProperty(value = "创建时间 ，不填")
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField(value = "UPDATE_TIME")
    @ApiModelProperty(value = "更新时间 ，不填")
    private Date updateTime;

    @TableField(exist = false)
    @ApiModelProperty(value = "如果没方案，需要新建挂载的方案")
    private LoadoutSchemeSnap loadoutScheme;

}