package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vire.code.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 链路规则表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-07-20 19:50:38
 */
@Data
@TableName("SXD_SCENARIO_LINK_RULE")
@ApiModel(value = "ScenarioLinkRule", description = "链路规则表实体类")
public class ScenarioLinkRule {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 规则JSON
     */
    @ApiModelProperty("规则JSON")
    @TableField("RULE_JSON")
    private String ruleJson;

}
