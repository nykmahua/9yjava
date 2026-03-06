package com.vire.code.scenario.core.entity.vo.scenario.internal;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;



import lombok.Data;

/**
 * <p>
 * 想定平台内部总线表InfoVO类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-03 18:08:33
 */
@Data
@ApiModel(value = "ScenarioPlatformInternalLinkInfoVO", description = "想定平台内部总线表InfoVO")
public class ScenarioPlatformInternalLinkInfoVO {

    @ApiModelProperty("ID")
    private Long id;

    @ApiModelProperty("想定ID")
    private Long scenarioId;

    @ApiModelProperty("平台ID")
    private Long platformId;

    @ApiModelProperty("组件ID")
    private Long componentId;

    @ApiModelProperty(value = "组件名称")
    private String componentName;

    @ApiModelProperty("链接组件ID")
    private Long linkComponentId;

    @ApiModelProperty("链接组件名称")
    private String linkComponentName;
}
