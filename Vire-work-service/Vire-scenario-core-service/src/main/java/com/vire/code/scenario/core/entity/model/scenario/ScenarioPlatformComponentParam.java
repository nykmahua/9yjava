package com.vire.code.scenario.core.entity.model.scenario;

import com.baomidou.mybatisplus.annotation.*;
import com.vire.code.base.mybatis.typehandlers.ListTypeHandler;
import com.vire.code.scenario.core.entity.model.ScenarioBaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 平台参数表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-06 10:25:08
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName(value = "SCENARIO_PLATFORM_COMPONENT_PARAM",autoResultMap = true)
@ApiModel(value = "ScenarioPlatformComponentParam", description = "平台参数表实体类")
public class ScenarioPlatformComponentParam extends ScenarioBaseEntity {

    /**
     * 平台ID
     */
    @ApiModelProperty(value = "平台ID")
    @TableField("PLATFORM_ID")
    private Long platformId;

    /**
     * 组件ID
     */
    @ApiModelProperty("组件ID")
    @TableField("COMPONENT_ID")
    private Long componentId;

    /**
     * 显示名称
     */
    @ApiModelProperty("显示名称")
    @TableField("DISPLAY_NAME")
    private String displayName;

    /**
     * 字段名称
     */
    @ApiModelProperty("字段名称")
    @TableField("NAME")
    private String name;

    /**
     * 值
     */
    @ApiModelProperty("值")
    @TableField("VALUE")
    private String value;

    /**
     * 默认值
     */
    @ApiModelProperty("默认值")
    @TableField("DEFAULT_VALUE")
    private String defaultValue;

    /**
     * 值类型
     */
    @ApiModelProperty("值类型")
    @TableField("VALUE_TYPE")
    private String valueType;

    /**
     * 单位
     */
    @ApiModelProperty("单位")
    @TableField("UNIT")
    private String unit;

    @ApiModelProperty(value = "是否修改")
    @TableField("IS_EDIT")
    private String isEdit;

    /**
     * 枚举值
     */
    @ApiModelProperty("枚举值")
    @TableField(value = "CANDIDATE_VALUES",typeHandler = ListTypeHandler.class)
    private List<String> candidateValues;

    @ApiModelProperty(value = "单位枚举值")
    @TableField(value = "CANDIDATE_UNITS",typeHandler = ListTypeHandler.class)
    private List<String> candidateUnits;
}
