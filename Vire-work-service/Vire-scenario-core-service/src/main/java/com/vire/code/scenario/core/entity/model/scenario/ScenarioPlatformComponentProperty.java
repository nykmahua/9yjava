package com.vire.code.scenario.core.entity.model.scenario;

import com.baomidou.mybatisplus.annotation.*;
import com.vire.code.scenario.core.entity.model.BaseEntity;
import com.vire.code.scenario.core.entity.model.ScenarioBaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * <p>
 * 平台组件属性表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-22 14:57:05
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("SXD_SCENARIO_PLATFORM_COMPONENT_PROPERTY")
@ApiModel(value = "ScenarioPlatformComponentProperty", description = "平台组件属性表实体类")
public class ScenarioPlatformComponentProperty extends BaseEntity {
    /**
     * 组件类型
     */
    @ApiModelProperty("组件类型")
    @TableField("COMPONENT_TYPE")
    private String componentType;

    /**
     * 属性名称
     */
    @ApiModelProperty("属性名称")
    @TableField("PROPERTY_NAME")
    private String propertyName;

    /**
     * 显示字段
     */
    @ApiModelProperty(value = "显示字段")
    @TableField("LABEL")
    private String label;

    /**
     * 显示类型
     */
    @ApiModelProperty("显示类型")
    @TableField("LABEL_TYPE")
    private String labelType;

    /**
     * 是否存在单位
     */
    @ApiModelProperty("是否存在单位")
    @TableField("EXIST_UNIT")
    private String existUnit;

    /**
     * 单位列表
     */
    @ApiModelProperty("单位列表")
    @TableField("UNIT_LIST")
    private String unitList;

    /**
     * 属性单位
     */
    @ApiModelProperty("属性单位")
    @TableField("PROPERTY_UNIT")
    private String propertyUnit;

    /**
     * 默认值
     */
    @ApiModelProperty("默认值")
    @TableField("DEFAULT_VALUE")
    private String defaultValue;

    /**
     * 默认单位值
     */
    @ApiModelProperty("默认单位值")
    @TableField("DEFAULT_UNIT")
    private String defaultUnit;

    /**
     * 是否显示
     */
    @ApiModelProperty("是否显示")
    @TableField("IS_VISIBLE")
    private String isVisible;

    /**
     * 脚本代码
     */
    @ApiModelProperty("脚本代码")
    @TableField("COMMAND")
    private String command;

    /**
     * 属于
     */
    @ApiModelProperty("属于")
    @TableField("BE_LONG_TO")
    private String beLongTo;
}
