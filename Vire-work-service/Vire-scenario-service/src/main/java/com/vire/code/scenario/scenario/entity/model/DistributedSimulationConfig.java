package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@TableName(value = "DISTRIBUTED_SIMULATION_CONFIG", autoResultMap = true)
@Data
public class DistributedSimulationConfig {
    /**
     * 主键
     */
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * DIS配置
     */
    @TableField(value = "DIS_INTERFACE", typeHandler = JacksonTypeHandler.class)
    private DisInterface disInterface;

    /**
     * XIO配置
     */
    @TableField(value = "XIO_INTERFACE", typeHandler = JacksonTypeHandler.class)
    private XioInterface xioInterface;

    /**
     * 想定ID
     */
    @TableField(value = "SCENARIO_ID")
    private Long scenarioId;

    /**
     * 启动文件
     */
    @TableField(value = "STARTUP_FILE")
    private String startupFile;

    @Data
    public static class DisInterface {
        @ApiModelProperty(value = "广播地址")
        private String broadcast;

        @ApiModelProperty(value = "端口")
        private int port;
    }

    @Data
    public static class XioInterface {
        @ApiModelProperty(value = "广播地址")
        private String broadcast;

        @ApiModelProperty(value = "端口")
        private int port;
    }

}