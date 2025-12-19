package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * <p>
 * 想定平台组件修改请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2025-12-18 10:37:25
 */
@Data
@ApiModel(value = "ScenarioPlatformComponentModifyRequest", description = "想定平台组件修改请求")
public class ScenarioPlatformComponentModifyRequest {

    /**
     * 组件名称
     */
    @ApiModelProperty(value = "组件名称", required = false)
    private String componentName;

    /**
     * 组件类型
     */
    @ApiModelProperty(value = "组件类型", required = false)
    private String componentType;

    /**
     * 组件类型名称
     */
    @ApiModelProperty(value = "组件类型名称", required = false)
    private String componentTypeName;

    /**
     * 平台ID
     */
    @ApiModelProperty(value = "平台ID", required = false)
    private Long platformId;

    /**
     * 想定ID
     */
    @ApiModelProperty(value = "想定ID", required = false)
    private Long scenarioId;

}
