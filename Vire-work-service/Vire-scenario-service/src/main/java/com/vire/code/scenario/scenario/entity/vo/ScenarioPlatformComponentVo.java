package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import lombok.Data;

/**
 * <p>
 * 想定平台组件Vo类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2025-12-18 10:37:25
 */
@Data
@ApiModel(value = "ScenarioPlatformComponentVo", description = "想定平台组件Vo类")
public class ScenarioPlatformComponentVo {

    private Long id;

    /**
     * 组件名称
     */
    @ApiModelProperty("组件名称")
    private String componentName;

    /**
     * 组件类型
     */
    @ApiModelProperty("组件类型")
    private String componentType;

    /**
     * 组件类型名称
     */
    @ApiModelProperty("组件类型名称")
    private String componentTypeName;

    /**
     * 平台ID
     */
    @ApiModelProperty("平台ID")
    private Long platformId;

    /**
     * 想定ID
     */
    @ApiModelProperty("想定ID")
    private Long scenarioId;

}
