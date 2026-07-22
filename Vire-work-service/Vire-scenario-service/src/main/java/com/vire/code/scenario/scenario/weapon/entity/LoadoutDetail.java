// LoadoutDetail.java
package com.vire.code.scenario.scenario.weapon.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 挂载明细实体类
 * 记录每个挂载点的具体挂载配置
 */
@Data
@TableName("LOADOUT_DETAIL")
public class LoadoutDetail {

    /**
     * 主键ID
     */
    @TableId(value = "ID", type = IdType.AUTO)
    @ApiModelProperty(value = "挂载点ID，在新建挂载方案时不填")
    private Long id;

    /**
     * 方案ID
     * 关联到loadout_scheme表
     */
    @TableField("SCHEME_ID")
    @ApiModelProperty(value = "方案ID，在新建方案时不填")
    private String schemeId;

    /**
     * 挂载点编号
     * 如：1,2,3... 表示第几个挂载点
     */
    @TableField("STATION_NO")
    @ApiModelProperty(value = "挂载点编号，必填")
    private Integer stationNo;

    /**
     * 武器类型
     */
    @TableField("WEAPON_TYPE")
    @ApiModelProperty(value = "武器类型，必填")
    private String weaponType;


    /**
     * 武器名称
     */
    @TableField("WEAPON_NAME")
    @ApiModelProperty(value = "武器名称，必填")
    private String weaponName;

    /**
     * 弹药描述
     */
    @TableField("DESCRIPTION")
    @ApiModelProperty(value = "武器描述，选填")
    private String description;

    /**
     * 创建时间
     */
    @TableField(value = "CREATE_TIME", fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建时间，不填")
    private Date createTime;


}