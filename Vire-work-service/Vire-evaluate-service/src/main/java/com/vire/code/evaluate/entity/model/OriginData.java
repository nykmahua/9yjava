package com.vire.code.evaluate.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * 原始数据实体类
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-11-11 19:26:47
 */
@Data
@TableName("EE_ORIGIN_DATA")
@ApiModel(value = "OriginData", description = "原始数据实体类")
public class OriginData {

    /**
     * 主键
     */
    @ApiModelProperty("主键")
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 值
     */
    @ApiModelProperty("值")
    @TableField("VALUE")
    private String value;

    /**
     * 数据集ID
     */
    @ApiModelProperty("数据集ID")
    @TableField("DATA_SET_ID")
    private Long dataSetId;

    /**
     * 数据项ID
     */
    @ApiModelProperty("数据项ID")
    @TableField("DATA_INFO_ID")
    private Long dataInfoId;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

}
