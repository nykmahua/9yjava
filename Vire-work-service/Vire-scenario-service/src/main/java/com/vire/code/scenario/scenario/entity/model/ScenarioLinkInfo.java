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
 * 想定-链路设置表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-07-20 15:18:48
 */
@Data
@TableName("SXD_SCENARIO_LINK_INFO")
@ApiModel(value = "ScenarioLinkInfo", description = "想定-链路设置表实体类")
public class ScenarioLinkInfo {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 想定ID
     */
    @ApiModelProperty("想定ID")
    @TableField("SCENARIO_ID")
    private Long scenarioId;


    /**
     * 链路设置JSON
     */
    @ApiModelProperty("链路设置JSON")
    @TableField("LINK_INFO_JSON")
    private String linkInfoJson;

}
