package com.vire.code.scenario.core.entity.model.scenario;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vire.code.scenario.core.entity.model.ScenarioBaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 指挥链平台表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-17 16:04:49
 */

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("SCENARIO_COMMAND_CHAIN_PLATFORM")
@ApiModel(value = "ScenarioCommandChainPlatform", description = "想定指挥链平台表实体类")
public class ScenarioCommandChainPlatform extends ScenarioBaseEntity {
    /**
     * 平台ID
     */
    @ApiModelProperty("平台ID")
    @TableField("PLATFORM_ID")
    private Long platformId;

    /**
     * 指挥官ID
     */
    @ApiModelProperty(value = "指挥官ID")
    @TableField("COMMANDER")
    private Long commander;

    /**
     * 指挥链ID
     */
    @ApiModelProperty("指挥链ID")
    @TableField("COMMAND_CHAIN_ID")
    private Long commandChainId;

}
