package com.vire.code.scenario.core.entity.model.scenario;

import com.baomidou.mybatisplus.annotation.*;
import com.vire.code.scenario.core.entity.model.BaseEntity;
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
@TableName("SXD_CHAIN_COMMAND")
@ApiModel(value = "ChainCommand", description = "指挥链表实体类")
public class ChainCommand extends ScenarioBaseEntity {
    /**
     * 指挥链名称
     */
    @ApiModelProperty("指挥链名称")
    @TableField("CHAIN_NAME")
    private String chainName;

    /**
     * 指挥官
     */
    @ApiModelProperty("指挥官")
    @TableField("COMMANDER")
    private String commander;
}
