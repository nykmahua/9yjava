package com.vire.code.scenario.core.entity.model.scenario;

import com.baomidou.mybatisplus.annotation.*;
import com.vire.code.scenario.core.entity.model.ScenarioBaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * <p>
 * 想定兵力编成表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-05 09:57:32
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("SCENARIO_FORCE_COMPOSITION")
@ApiModel(value = "ScenarioForceComposition", description = "想定兵力编成表实体类")
public class ScenarioForceComposition extends ScenarioBaseEntity {

    /**
     * 名称
     */
    @ApiModelProperty("名称")
    @TableField("NAME")
    private String name;

    /**
     * 阵营
     */
    @ApiModelProperty("阵营")
    @TableField("SIDE")
    private String side;

    /**
     * 是否基础设施
     */
    @ApiModelProperty("是否基础设施")
    @TableField("IS_INFRASTRUCTURE")
    private String isInfrastructure;

    /**
     * 父ID
     */
    @ApiModelProperty("父ID")
    @TableField("PARENT_ID")
    private Long parentId;

    /**
     * 类型(0：编组；1：平台)
     */
    @ApiModelProperty("类型(0：编组；1：平台)")
    @TableField("TYPE")
    private String type;

    /**
     * 平台类型ID
     */
    @ApiModelProperty("平台类型ID")
    @TableField("PLATFORM_TYPE_ID")
    private Long platformTypeId;

    @ApiModelProperty(value = "平台类型名称")
    @TableField("PLATFORM_TYPE_NAME")
    private String platformTypeName;

    @ApiModelProperty(value = "分类名称")
    @TableField("CATEGORY_NAME")
    private String categoryName;

}
