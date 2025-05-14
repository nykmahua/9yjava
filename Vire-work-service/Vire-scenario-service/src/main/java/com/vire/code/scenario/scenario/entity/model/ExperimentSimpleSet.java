package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/5 16:22
 */
@Data
@TableName("SXD_EXPERIMENT_SIMPLE_SET")
public class ExperimentSimpleSet {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long designId;
    private String designMethod;
    private String methodParams;
    //样本数量
    private Long dataSize;
    private String data;
    @TableField("DATA_SET_NAME")
    private String dataSetName;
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
