package com.vire.code.scenario.core.entity.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.vire.code.base.entity.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;


@Data
@EqualsAndHashCode(callSuper = true)
public class ScenarioBaseEntity extends BaseEntity {

    /**
     * 想定ID
     */
    @ApiModelProperty("想定ID")
    @TableField("SCENARIO_ID")
    private Long scenarioId;

    /**
     * 版本ID
     */
    @ApiModelProperty(value = "版本ID")
    @TableField("VERSION_ID")
    private Long versionId;
}
