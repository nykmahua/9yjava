package com.vire.code.scenario.core.entity.form.scenario.external;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * <p>
 * 想定平台外部链接创建请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-03 12:19:04
 */
@Data
@ApiModel(value = "ScenarioPlatformExternalLinkSaveRequest", description = "想定平台外部链接创建请求")
public class ScenarioPlatformExternalLinkSaveRequest {

    @ApiModelProperty(value = "想定ID", required = true)
    @NotNull(message = "想定ID不能为空")
    private Long scenarioId;

    @ApiModelProperty(value = "平台ID",required = true)
    @NotNull(message = "平台ID不能为空")
    private Long platformId;

    @ApiModelProperty(value = "外部链接数据")
    @NotEmpty(message = "外部链接数据不能为空")
    @Valid
    private List<@NotNull(message = "外部链接数据不能为空") ScenarioPlatformExternalLinkSaveInfoRequest> externalLinkSaveInfoList;



    @Data
    public static class ScenarioPlatformExternalLinkSaveInfoRequest {
        @ApiModelProperty(value = "处理器", required = true)
        @NotNull(message = "处理器ID不能为空")
        private Long processorId;

        @ApiModelProperty(value = "发送设备", required = true)
        @NotNull(message = "发送设备不能为空")
        private Long transmittingEquipment;

        @ApiModelProperty(value = "指挥链")
        private Long commandChainId;

        @ApiModelProperty(value = "指挥层级")
        private String commandLevel;

        @ApiModelProperty(value = "接收设备")
        private Long receivingEquipment;

        @ApiModelProperty(value = "目的平台")
        private Long purposePlatform;

        @ApiModelProperty(value = "IP地址")
        private String ipAddress;

        @ApiModelProperty(value = "组")
        private String group;

        @ApiModelProperty(value = "外部链接类型", required = true)
        @NotBlank(message = "外部链接类型;command_chain:指挥链;platform:平台;assign_ip:指定IP;group:组")
        private String externalLinkType;
    }




}
