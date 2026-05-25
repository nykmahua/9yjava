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
 * 想定行为树数据实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-05-22 16:49:20
 */
@Data
@TableName("SXD_SCENARIO_BEHAVIOR")
@ApiModel(value = "ScenarioBehavior", description = "想定行为树数据实体类")
public class ScenarioBehavior{

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("平台名称")
    @TableField("PLATFORM_NAME")
    private String platformName;

    @ApiModelProperty("行为名称")
    @TableField("PROCESS_NAME")
    private String processName;

    @ApiModelProperty("行为树结构")
    @TableField("BEHAVIOR_JSON")
    private String behaviorJson;

    @ApiModelProperty("想定ID")
    @TableField("SCENARIO_ID")
    private Long scenarioId;

    @ApiModelProperty(value = "开机时间")
    @TableField("START_TIME")
    private String startTime;

    @ApiModelProperty(value = "关机时间")
    @TableField("END_TIME")
    private String endTime;

//    @ApiModelProperty(value = "行为类型")
//    @TableField("BEHAVIOR_TYPE")
//    private String behaviorType;

}
