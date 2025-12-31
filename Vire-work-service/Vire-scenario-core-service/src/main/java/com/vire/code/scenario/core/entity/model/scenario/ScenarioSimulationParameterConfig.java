package com.vire.code.scenario.core.entity.model.scenario;

import com.baomidou.mybatisplus.annotation.*;
import com.vire.code.scenario.core.entity.model.ScenarioBaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 想定仿真参数配置表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-29 12:03:25
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("SCENARIO_SIMULATION_PARAMETER_CONFIG")
@ApiModel(value = "ScenarioSimulationParameterConfig", description = "想定仿真参数配置表实体类")
public class ScenarioSimulationParameterConfig extends ScenarioBaseEntity {

    /**
     * 配置
     */
    @ApiModelProperty(value = "配置")
    @TableField("CONFIG")
    private String config;

    /**
     * 通用配置
     */
    @ApiModelProperty(value = "通用配置")
    @TableField("GENERAL_CONFIG")
    private String generalConfig;

}
