package com.vire.code.scenario.core.entity.vo.scenario.external;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;



import lombok.Data;

import java.util.List;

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

    private List<ScenarioPlatformExternalLinkInfo> commandChain;


    @Data
    public static class ScenarioPlatformExternalLinkInfo {
        /**
         * ID
         */
        @ApiModelProperty("ID")
        private Long id;

        /**
         * 处理器
         */
        @ApiModelProperty("处理器")
        private Long processorId;

        /**
         * 发送设备
         */
        @ApiModelProperty("发送设备")
        private Long transmittingEquipment;

        /**
         * 指挥链
         */
        @ApiModelProperty("指挥链")
        private Long commandChainId;

        /**
         * 指挥层级
         */
        @ApiModelProperty("指挥层级")
        private String commandLevel;

        /**
         * 接收设备
         */
        @ApiModelProperty("接收设备")
        private Long receivingEquipment;

        /**
         * 目的平台
         */
        @ApiModelProperty("目的平台")
        private Long purposePlatform;

        /**
         * IP地址
         */
        @ApiModelProperty("IP地址")
        private String ipAddress;

        /**
         * 组
         */
        @ApiModelProperty("组")
        private String group;

        /**
         * 外部链接类型
         */
        @ApiModelProperty("外部链接类型")
        private String externalLinkType;
    }
}
