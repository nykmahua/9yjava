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
@TableName("LOAD_LIBRARY_PLATFORM_WEAPON")
@ApiModel(value = "模型库武器类型挂载实请求参数")
public class LoadLibraryPlatformWeapon {

    /**
     * 主键ID
     */
    @TableId(value = "ID", type = IdType.AUTO)
    @ApiModelProperty(value = "主键ID，关联时不填")
    private Long id;

    /**
     * 模型库名称
     */
    @TableField("LIBRARY_NAME")
    @ApiModelProperty(value = "模型库名称，必填")
    private String libraryName;


    /**
     * 模型库版本
     */
    @TableField("LIBRARY_VERSION")
    @ApiModelProperty(value = "模型库版本，必填")
    private String libraryVersion;

    /**
     * 平台类型
     * 如：歼-16、轰-6K等
     */
    @TableField("PLATFORM_TYPE")
    @ApiModelProperty(value = "平台类型，必填")
    private String platformType;


    /**
     * 模型库id
     */
    @TableField("LIBRARY_ID")
    @ApiModelProperty(value = "模型库id，必填", required = true)
    private String libraryId;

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
    @ApiModelProperty(value = "方案快照表id，创建时不需要填，查询时选填")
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
    @ApiModelProperty(value = "挂载的细节")
    private LoadoutSchemeSnap loadoutScheme;

}