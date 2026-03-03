package com.vire.code.scenario.core.entity.model.scenario;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vire.code.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 想定平台外部链接实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-03 12:19:04
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("SCENARIO_PLATFORM_EXTERNAL_LINK")
@ApiModel(value = "ScenarioPlatformExternalLink", description = "想定平台外部链接实体类")
public class ScenarioPlatformExternalLink extends BaseEntity {


    /**
     * 想定ID
     */
    @ApiModelProperty("想定ID")
    @TableField("SCENARIO_ID")
    private Long scenarioId;

    @ApiModelProperty("平台ID")
    @TableField("PLATFORM_ID")
    private Long platformId;

    /**
     * 版本ID
     */
    @ApiModelProperty("版本ID")
    @TableField("VERSION_ID")
    private Long versionId;


    /**
     * 处理器
     */
    @ApiModelProperty("处理器")
    @TableField("PROCESSOR_ID")
    private Long processorId;


    /**
     * 发送设备
     */
    @ApiModelProperty("发送设备")
    @TableField("TRANSMITTING_EQUIPMENT")
    private Long transmittingEquipment;


    /**
     * 指挥链
     */
    @ApiModelProperty("指挥链")
    @TableField("COMMAND_CHAIN_ID")
    private Long commandChainId;


    /**
     * 指挥层级
     */
    @ApiModelProperty("指挥层级")
    @TableField("COMMAND_LEVEL")
    private String commandLevel;


    /**
     * 接收设备
     */
    @ApiModelProperty("接收设备")
    @TableField("RECEIVING_EQUIPMENT")
    private Long receivingEquipment;


    /**
     * 目的平台
     */
    @ApiModelProperty("目的平台")
    @TableField("PURPOSE_PLATFORM")
    private Long purposePlatform;


    /**
     * IP地址
     */
    @ApiModelProperty("IP地址")
    @TableField("IP_ADDRESS")
    private String ipAddress;


    /**
     * 组
     */
    @ApiModelProperty("组")
    @TableField("GROUP")
    private String group;


    /**
     * 外部链接类型
     */
    @ApiModelProperty("外部链接类型")
    @TableField("EXTERNAL_LINK_TYPE")
    private String externalLinkType;

}
