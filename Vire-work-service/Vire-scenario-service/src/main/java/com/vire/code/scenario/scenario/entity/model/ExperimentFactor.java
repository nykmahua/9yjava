package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/5 16:01
 */
@Data
@TableName("SXD_EXPERIMENT_FACTOR")
public class ExperimentFactor {
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 方案id
     */
    private Long designId;

    /**
     * 因子排序
     */
    private Integer orderNum;

    /**
     * 作用域：实体、宏定义
     */
    private String scope;
    /**
     * 因子名称
     */
    private String name;
    /**
     * 因子中文名称
     */
    private String nameZh;
    /**
     * 因子类型
     */
    private String type;
    /**
     * 参数名称
     */
    private String paramName;
    /**
     * 参数类型
     */
    private String paramType;
    /**
     * 参数单位
     */
    private String paramUnit;
    /**
     * 平台名称
     */
    private String platformName;
    /**
     * 组件名称
     */
    private String componentName;

    @TableField(value = "created_time", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    @TableField(value = "updated_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
    @TableField(value = "created_by", fill = FieldFill.INSERT)
    private Long createdBy;
    @TableField(value = "updated_by", fill = FieldFill.INSERT_UPDATE)
    private Long updatedBy;
    private Integer isDelete;
}
