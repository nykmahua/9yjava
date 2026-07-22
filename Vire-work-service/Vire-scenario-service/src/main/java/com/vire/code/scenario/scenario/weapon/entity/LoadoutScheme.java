// LoadoutScheme.java
package com.vire.code.scenario.scenario.weapon.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 挂载方案实体类
 * 直接关联到主武器的挂载配置方案
 */
@Data
@TableName("LOADOUT_SCHEME")
public class LoadoutScheme {

    /**
     * 主键ID
     */
    @TableId(value = "ID", type = IdType.AUTO)
    @ApiModelProperty(value = "方案id,在新建方案时不填写")
    private Long id;

    /**
     * 方案名称
     * 如：空战配置、对地攻击配置等
     */
    @TableField("SCHEME_NAME")
    @ApiModelProperty(value = "方案名称，新建方案时必填")
    private String schemeName;

    /**
     * 方案描述
     */
    @TableField("DESCRIPTION")
    @ApiModelProperty(value = "方案描述，选填")
    private String description;


    /**
     * 创建时间
     */
    @TableField(value = "CREATE_TIME")
    @ApiModelProperty(value = "创建时间，不填")
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField(value = "UPDATE_TIME")
    @ApiModelProperty(value = "更新时间，不填")
    private Date updateTime;

    /**
     * 当前挂载点数量
     */
    @TableField(value = "LOAD_NUM")
    @ApiModelProperty(value = "当前挂载点数量，不填")
    private int loadNum;


    /**
     * 挂架
     */
    @TableField(value = "LOAD_SHELF")
    @ApiModelProperty(value = "挂架")
    private int loadShelf;

    /**
     * 最大挂载点数量
     */
    @TableField(value = "MAX_LOAD_NUM")
    @ApiModelProperty(value = "最大挂载点数量，必填")
    private String maxLoadNum;

    /**
     * 主武器 填写挂载点
     */
    @TableField("MAIN_WEAPON")
    @ApiModelProperty(value = "主武器 填写挂载点")
    private String mainWeapon;

    /**
     * 武器类型
     */
    @TableField(value = "PLATFORM_TYPE", fill = FieldFill.INSERT)
    @ApiModelProperty(value = "武器类型，不填")
    private String platformType;

    @TableField(exist = false)
    @ApiModelProperty(value = "挂载点集合")
    private List<LoadoutDetail> loadoutDetails;
}