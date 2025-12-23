package com.vire.code.scenario.core.entity.model.scenario;

import com.baomidou.mybatisplus.annotation.*;
import com.vire.code.scenario.core.entity.model.ScenarioBaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 指挥链表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-17 15:01:36
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("SCENARIO_COMMAND_CHAIN")
@ApiModel(value = "ScenarioCommandChain", description = "想定指挥链表实体类")
public class ScenarioCommandChain extends ScenarioBaseEntity {
    /**
     * 指挥链名称
     */
    @ApiModelProperty("指挥链名称")
    @TableField("COMMAND_CHAIN_NAME")
    private String commandChainName;

    /**
     * 指挥官
     */
    @ApiModelProperty("指挥官")
    @TableField("COMMANDER")
    private String commander;
}
