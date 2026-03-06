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
 * 想定网络配置表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-03 10:42:19
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("SCENARIO_NETWORK_CONFIG")
@ApiModel(value = "ScenarioNetworkConfig", description = "想定网络配置表实体类")
public class ScenarioNetworkConfig extends ScenarioBaseEntity {


    /**
     * 网络名称
     */
    @ApiModelProperty("网络名称")
    @TableField("NETWORK_NAME")
    private String networkName;


    /**
     * 网络类型
     */
    @ApiModelProperty("网络类型")
    @TableField("NETWORK_TYPE")
    private String networkType;
}
