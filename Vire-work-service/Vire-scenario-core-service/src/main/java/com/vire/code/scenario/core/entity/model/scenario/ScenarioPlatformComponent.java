package com.vire.code.scenario.core.entity.model.scenario;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vire.code.scenario.core.entity.model.ScenarioBaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * <p>
 * 想定平台组件实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-18 10:37:25
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("SCENARIO_PLATFORM_COMPONENT")
@ApiModel(value = "ScenarioPlatformComponent", description = "想定平台组件实体类")
public class ScenarioPlatformComponent extends ScenarioBaseEntity {
    /**
     * 组件名称
     */
    @ApiModelProperty("组件名称")
    @TableField("COMPONENT_NAME")
    private String componentName;

    /**
     * 组件类型
     */
    @ApiModelProperty("组件类型")
    @TableField("COMPONENT_TYPE")
    private String componentType;

    /**
     * 组件类型名称
     */
    @ApiModelProperty("组件类型名称")
    @TableField("COMPONENT_TYPE_NAME")
    private String componentTypeName;

    /**
     * 平台ID
     */
    @ApiModelProperty("平台ID")
    @TableField("PLATFORM_ID")
    private Long platformId;

    @ApiModelProperty(value = "组件原名称")
    @TableField("COMPONENT_ORIGINAL_NAME")
    private String componentOriginalName;

    @ApiModelProperty(value = "模板")
    @TableField("TEMPLATE")
    private String template;

    @ApiModelProperty(value = "是否平台类型组件")
    @TableField("IS_PLATFORM_TYPE_COMPONENT")
    private String isPlatformTypeComponent;

    @ApiModelProperty(value = "额外脚本")
    @TableField("EXTRA_SCRIPT")
    private String extraScript;
}
