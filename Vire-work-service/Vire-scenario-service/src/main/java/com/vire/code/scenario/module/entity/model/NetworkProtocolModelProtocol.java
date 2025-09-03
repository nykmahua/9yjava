package com.vire.code.scenario.module.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


@TableName(value ="NETWORK_PROTOCOL_MODEL_PROTOCOL")
@Data
public class NetworkProtocolModelProtocol {
    /**
     * 主键
     */
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 协议层ID
     */
        @TableField(value = "LAYER_ID")
    private Long layerId;

    /**
     * 协议ID
     */
    @TableField(value = "PROTOCOL_ID")
    private Long protocolId;

    /**
     * 模型ID
     */
    @TableField(value = "MODEL_ID")
    private Long modelId;
}