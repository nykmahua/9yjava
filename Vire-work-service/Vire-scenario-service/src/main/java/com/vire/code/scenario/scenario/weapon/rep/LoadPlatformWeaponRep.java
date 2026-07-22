// MainWeapon.java
package com.vire.code.scenario.scenario.weapon.rep;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vire.code.scenario.scenario.weapon.entity.LoadoutScheme;
import com.vire.code.scenario.scenario.weapon.entity.LoadoutSchemeSnap;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 主武器实体类
 * 在想定+平台下唯一确定一个主武器
 */
@Data
@ApiModel(value = "查询武器挂载返回对象")
public class LoadPlatformWeaponRep {

    /**
     * 主键ID
     */
    @ApiModelProperty(value = "挂载表的主键ID，关联时不填")
    private Long id;

    /**
     * 想定ID
     * 关联到想定表，标识该武器属于哪个想定
     */

    @ApiModelProperty(value = "想定ID")
    private String scenarioId;

    /**
     * 平台名称
     * 如：歼-16、轰-6K等
     */

    @ApiModelProperty(value = "平台名称")
    private String platformName;


    /**
     * 当前挂载点
     * 该武器当前的挂载点数量
     */

    @ApiModelProperty(value = "该武器当前的挂载点数量 ")
    private Integer currentStations;


    /**
     * 描述信息
     */

    @ApiModelProperty(value = "描述信息")
    private String description;


    /**
     * 主武器使用状态 1-在使用 0-未使用
     */

    @ApiModelProperty(value = "快照方案表id")
    private String schemeId;


    /**
     * 创建时间
     */
    @TableField(value = "CREATE_TIME")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 更新时间
     */

    @ApiModelProperty(value = "更新时间")
    private Date updateTime;


    @ApiModelProperty(value = "模型库名称")
    private String libraryName;

    @ApiModelProperty(value = "模型库版本")
    private String libraryVersion;

    @ApiModelProperty(value = "平台类型")
    private String platformType;

    @ApiModelProperty(value = "是否已有挂载方案 0-没有 1-有 ,默认是 0")
    private String useState ="0";

    @ApiModelProperty(value = "挂载的方案")
    private LoadoutSchemeSnap loadoutScheme;


}