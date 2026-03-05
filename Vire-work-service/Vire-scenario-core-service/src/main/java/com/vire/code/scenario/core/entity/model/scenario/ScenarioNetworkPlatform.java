package com.vire.code.scenario.core.entity.model.scenario;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vire.code.base.entity.BaseEntity;
import com.vire.code.scenario.core.entity.model.ScenarioBaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 想定网络平台设备表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-03 10:42:20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("SCENARIO_NETWORK_PLATFORM")
@ApiModel(value = "ScenarioNetworkPlatform", description = "想定网络平台设备表实体类")
public class ScenarioNetworkPlatform extends ScenarioBaseEntity {


    /**
     * 网络ID
     */
    @ApiModelProperty("网络ID")
    @TableField("NETWORK_ID")
    private Long networkId;


    /**
     * 平台ID
     */
    @ApiModelProperty("平台ID")
    @TableField("PLATFORM_ID")
    private Long platformId;


    /**
     * 组件ID
     */
    @ApiModelProperty("组件ID")
    @TableField("COMPONENT_ID")
    private Long componentId;

    /**
     * 平台名称
     */
    @ApiModelProperty(value = "平台名称")
    @TableField("PLATFORM_NAME")
    private String platformName;

    /**
     * 设备名称
     */
    @ApiModelProperty(value = "设备名称")
    @TableField("COMPONENT_NAME")
    private String componentName;

}
