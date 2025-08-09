package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

@Data
public class LcForceExpand {

    /**
     * 扩展字段ID
     */
    @TableField(value = "ID")
    private Long id;

    /**
     * 所属业务ID
     */
    @TableField(value = "OPERATION_ID")
    private Long operationId;

    /**
     * 所属业务
     */
    @TableField(value = "OPERATION_NAME")
    private String operationName;

    /**
     * 扩展字段
     */
    @TableField(value = "KEY")
    private String key;

    /**
     * 扩展值
     */
    @TableField(value = "VALUE")
    private String value;
}
