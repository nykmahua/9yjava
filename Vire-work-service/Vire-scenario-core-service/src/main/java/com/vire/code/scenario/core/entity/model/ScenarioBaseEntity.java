package com.vire.code.scenario.core.entity.model;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;


@Data
@EqualsAndHashCode(callSuper = true)
public class ScenarioBaseEntity extends BaseEntity{

    /**
     * 想定ID
     */
    @ApiModelProperty("想定ID")
    @TableField("SCENARIO_ID")
    private Long scenarioId;
}
