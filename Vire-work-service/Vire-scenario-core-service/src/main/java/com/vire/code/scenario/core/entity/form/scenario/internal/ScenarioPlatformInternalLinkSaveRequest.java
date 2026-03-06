package com.vire.code.scenario.core.entity.form.scenario.internal;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * <p>
 * 想定平台内部总线表创建请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-03 18:08:33
 */
@Data
@ApiModel(value = "ScenarioPlatformInternalLinkSaveRequest", description = "想定平台内部总线表创建请求")
public class ScenarioPlatformInternalLinkSaveRequest {

    @ApiModelProperty(value = "想定ID", required = true)
    @NotNull(message = "想定ID不能为空")
    private Long scenarioId;

    @ApiModelProperty(value = "平台ID", required = true)
    @NotNull(message = "平台ID不能为空")
    private Long platformId;

    @ApiModelProperty(value = "内部总线详细信息",required = true)
    @NotEmpty(message = "内部总线信息不能为空")
    private List<PlatformInternalLinkSaveInfo> platformInternalLinkSaveInfoList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PlatformInternalLinkSaveInfo {

        @ApiModelProperty(value = "组件ID", required = true)
        @NotNull(message = "组件ID不能为空")
        private Long componentId;

        @ApiModelProperty(value = "组件名称",required = true)
        @NotBlank(message = "组件名称不能为空")
        private String componentName;

        @ApiModelProperty(value = "链接组件ID", required = true)
        @NotNull(message = "链接组件ID")
        private Long linkComponentId;

        @ApiModelProperty(value = "链接组件名称", required = true)
        @NotBlank(message = "链接组件名称不能为空")
        private String linkComponentName;

    }


}
