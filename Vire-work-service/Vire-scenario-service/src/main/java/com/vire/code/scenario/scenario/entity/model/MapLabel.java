package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vire.code.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 地图标注表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-02 09:55:24
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("MAP_LABEL")
@ApiModel(value = "MapLabel", description = "地图标注表实体类")
public class MapLabel extends BaseEntity {


    /**
     * 名称
     */
    @ApiModelProperty("名称")
    @TableField("NAME")
    private String name;


    /**
     * 概述
     */
    @ApiModelProperty("概述")
    @TableField("DESCRIPTION")
    private String description;


    /**
     * 点位集
     */
    @ApiModelProperty("点位集")
    @TableField("POINT_SET")
    private String pointSet;

    /**
     * 想定 ID
     */
    @ApiModelProperty(value = "想定ID")
    @TableField("SCENARIO_ID")
    private Long scenarioId;

    /**
     * 想定类型;SCENARIO_V1:旧版本想定;SCENARIO_V2:新版本想定
     */
    @ApiModelProperty(value = "想定类型;SCENARIO_V1:旧版本想定;SCENARIO_V2:新版本想定")
    @TableField("SCENARIO_TYPE")
    private Integer scenarioType;

}
