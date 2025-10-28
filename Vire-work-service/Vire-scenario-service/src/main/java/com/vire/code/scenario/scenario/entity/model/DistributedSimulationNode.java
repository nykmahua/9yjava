package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vire.code.scenario.common.typehandlers.ListTypeHandler;
import lombok.Data;

import java.util.List;

@TableName(value = "DISTRIBUTED_SIMULATION_NODE", autoResultMap = true)
@Data
public class DistributedSimulationNode {
    /**
     * 主键
     */
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 节点名称
     */
    @TableField(value = "NAME")
    private String name;

    /**
     * 分组名称
     */
    @TableField(value = "GROUP_NAME")
    private String groupName;

    /**
     * 引擎地址
     */
    @TableField(value = "ENGINE_URL")
    private String engineUrl;

    /**
     * 是否允许控制其他节点
     */
    @TableField(value = "ALLOW_CONTROL_OTHERS")
    private boolean allowControlOthers;

    /**
     * 实体列表
     */
    @TableField(value = "ENTITIES", typeHandler = ListTypeHandler.class)
    private List<String> entities;

    /**
     * 类型列表
     */
    @TableField(value = "TYPES", typeHandler = ListTypeHandler.class)
    private List<String> types;

    /**
     * 想定推演用户
     */
    @TableField(value = "USER_ID")
    private Long userId;

    /**
     * 分发想定ID
     */
    @TableField(value = "SCENARIO_ID")
    private Long scenarioId;

    /**
     * 分布式仿真配置ID
     */
    @TableField(value = "CONFIG_ID")
    private Long configId;

}