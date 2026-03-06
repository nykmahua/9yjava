package com.vire.code.scenario.core.entity.vo.scenario.external;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;



import lombok.Data;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * <p>
 * 想定平台外部链接InfoVO类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-03 12:19:04
 */
@Data
@ApiModel(value = "ScenarioPlatformExternalLinkInfoVO", description = "想定平台外部链接InfoVO")
public class ScenarioPlatformExternalLinkInfoVO {

    @ApiModelProperty(value = "平台ID")
    private Long platformId;

    @ApiModelProperty(value = "发送到指挥链数据")
    private List<ScenarioPlatformExternalLinkInfo> commandChain;

    @ApiModelProperty(value = "发送到平台数据")
    private List<ScenarioPlatformExternalLinkInfo> platform;

    @ApiModelProperty(value = "发送到指定IP数据")
    private List<ScenarioPlatformExternalLinkInfo> assignIP;

    @ApiModelProperty(value = "发送到组数据")
    private List<ScenarioPlatformExternalLinkInfo> group;

    @ApiModelProperty(value = "处理器ID")
    private Set<Long> processorIdSet;


    @Data
    public static class ScenarioPlatformExternalLinkInfo {

        @ApiModelProperty("ID")
        private Long id;

        @ApiModelProperty("处理器")
        private Long processorId;

        @ApiModelProperty(value = "处理器名称")
        private String processorName;

        @ApiModelProperty("发送设备")
        private Long transmittingEquipment;

        @ApiModelProperty(value = "发送设备名称")
        private String transmittingEquipmentName;

        @ApiModelProperty("指挥链")
        private Long commandChainId;

        @ApiModelProperty("指挥链名称")
        private String commandChainName;

        @ApiModelProperty("指挥层级")
        private String commandLevel;

        @ApiModelProperty("接收设备")
        private Long receivingEquipment;

        @ApiModelProperty("接收设备名称")
        private String receivingEquipmentName;

        @ApiModelProperty("目的平台")
        private Long purposePlatform;

        @ApiModelProperty("目的平台名称")
        private String purposePlatformName;

        @ApiModelProperty("IP地址")
        private String ipAddress;

        @ApiModelProperty("组")
        private Long group;

        @ApiModelProperty("组名称")
        private String groupName;

    }
}
