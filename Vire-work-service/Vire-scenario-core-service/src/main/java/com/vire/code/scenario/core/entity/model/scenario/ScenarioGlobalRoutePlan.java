package com.vire.code.scenario.core.entity.model.scenario;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * 路径规划表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 17:52:39
 */
@Data
@TableName("SCENARIO_GLOBAL_ROUTE_PLAN")
@ApiModel(value = "ScenarioGlobalRoutePlan", description = "路径规划表实体类")
public class ScenarioGlobalRoutePlan {
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 路径名称
     */
    @ApiModelProperty("路径名称")
    @TableField("ROUTE_NAME")
    private String routeName;

    /**
     * 入航点
     */
    @ApiModelProperty("入航点")
    @TableField("ENTRY_POINT")
    private String entryPoint;

    /**
     * 出航点
     */
    @ApiModelProperty("出航点")
    @TableField("DEPARTURE_POINT")
    private String departurePoint;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    /**
     * 创建人
     */
    @ApiModelProperty("创建人")
    @TableField(value = "CREATED_BY", fill = FieldFill.INSERT)
    private String createdBy;

    /**
     * 修改时间
     */
    @ApiModelProperty("修改时间")
    @TableField(value = "UPDATED_TIME", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    /**
     * 修改人
     */
    @ApiModelProperty("修改人")
    @TableField(value = "UPDATED_BY", fill = FieldFill.INSERT_UPDATE)
    private String updatedBy;

    /**
     * 是否删除
     */
    @ApiModelProperty("是否删除")
    @TableField("IS_DELETE")
    private String isDelete;

}
