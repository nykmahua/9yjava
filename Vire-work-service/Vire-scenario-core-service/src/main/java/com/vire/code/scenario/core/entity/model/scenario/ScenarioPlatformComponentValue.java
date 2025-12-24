package com.vire.code.scenario.core.entity.model.scenario;

import com.baomidou.mybatisplus.annotation.*;
import com.vire.code.scenario.core.entity.model.ScenarioBaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * <p>
 * 想定平台组件属性值表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-22 15:19:46
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("SCENARIO_PLATFORM_COMPONENT_VALUE")
@ApiModel(value = "ScenarioPlatformComponentValue", description = "想定平台组件属性值表实体类")
public class ScenarioPlatformComponentValue extends ScenarioBaseEntity {
    /**
     * 组件ID
     */
    @ApiModelProperty("组件ID")
    @TableField("COMPONENT_ID")
    private Long componentId;

    /**
     * 属性ID
     */
    @ApiModelProperty("属性ID")
    @TableField("COMPONENT_PROPERTY_ID")
    private Long componentPropertyId;

    /**
     * 属性值
     */
    @ApiModelProperty("属性值")
    @TableField("PROPERTY_VALUE")
    private String propertyValue;

    /**
     * 单位值
     */
    @ApiModelProperty("单位值")
    @TableField("PROPERTY_UNIT")
    private String propertyUnit;

    /**
     * 平台 ID
     */
    @ApiModelProperty(value = "平台ID")
    @TableField("PLATFORM_ID")
    private Long platformId;
}
