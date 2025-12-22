package com.vire.code.scenario.core.entity.model.scenario;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 想定平台组件实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-18 10:37:25
 */
@Data
@TableName("SXD_SCENARIO_PLATFORM_COMPONENT")
@ApiModel(value = "ScenarioPlatformComponent", description = "想定平台组件实体类")
public class ScenarioPlatformComponent {
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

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

    /**
     * 想定ID
     */
    @ApiModelProperty("想定ID")
    @TableField("SCENARIO_ID")
    private Long scenarioId;

}
