package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2025/1/2 16:27
 */
@Data
public class EditPlatExternalLinkPara {

    @NotBlank(message = "想定编辑id不能为空")
    @ApiModelProperty(value = "编辑id", required = true)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;

    @ApiModelProperty("平台名称")
    private String platformName;

    @ApiModelProperty(value = "是否开启调试", notes = "默认为false", required = false)
    private boolean debug = false;

    @ApiModelProperty("平台内部链接信息")
    @Valid
    private List<Link> extLinks;

    @Data
    @ApiModel("EditPlatExternalLinkPara-Link")
    public static class Link {
        @ApiModelProperty(value = "ip地址", notes = "仅用于 reportType为3", example = "192.168.1.1/24")
        private String ip;

        @ApiModelProperty(value = "处理器名称", required = true)
        @NotBlank(message = "处理器名称不能为空")
        private String processorName;

        @ApiModelProperty(notes = "枚举值，eCommandChain：0， ePlatform：1， eGroup：2，eIp：3", required = true)
        @NotNull(message = "reportType不能为空")
        private Integer reportType;

        @ApiModelProperty(notes = "仅用于 reportType为0, 枚举值，commander：0， peers：1， subordinates：2")
        private Integer commandTier;

        @ApiModelProperty(value = "源组件名", required = true)
        @NotBlank(message = "源组件名不能为空")
        private String sourceComponentName;

        @ApiModelProperty(value = "目标组件名", notes = "reportType值为0/1 时，此字段为必须")
        private String targetComponentName;

        @ApiModelProperty(value = "目标名称", notes = "根据reportType值不同，此字段有不同含义： 0 - 目标指挥链名; 1 - 目标平台名; 2 - 目标分组名")
        private String targetName;

    }

}
