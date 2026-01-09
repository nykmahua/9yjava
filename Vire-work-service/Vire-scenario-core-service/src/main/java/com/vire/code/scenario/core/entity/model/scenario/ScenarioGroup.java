package com.vire.code.scenario.core.entity.model.scenario;

import com.baomidou.mybatisplus.annotation.*;
import com.vire.code.scenario.core.entity.model.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * <p>
 * 想定组实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-09 11:49:15
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("SCENARIO_GROUP")
@ApiModel(value = "ScenarioGroup", description = "想定组实体类")
public class ScenarioGroup extends BaseEntity {

    /**
     * 想定组名称
     */
    @ApiModelProperty("想定组名称")
    @TableField("SCENARIO_GROUP_NAME")
    private String scenarioGroupName;

    /**
     * 备注
     */
    @ApiModelProperty("备注")
    @TableField("REMARK")
    private String remark;

    /**
     * 是否案例库
     */
    @ApiModelProperty("是否案例库")
    @TableField("IS_CASE_LIBRARY")
    private Integer isCaseLibrary;

}
