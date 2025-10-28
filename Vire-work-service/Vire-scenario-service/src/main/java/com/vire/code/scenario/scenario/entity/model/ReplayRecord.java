package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;

/**
 * 仿真运行回收文件
 *
 * @author luohuanran@vire.cn
 * @date 2024/9/2 19:21
 */
@Data
@TableName(value = "SXD_REPLAY_FILE")
public class ReplayRecord {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField(value = "SOURCE_ID")
    private Long sourceId;

    @TableField(value = "NAME")
    private String name;

    /**
     * 回放文件类型,
     * 1 仿真运行后的回放文件
     * 2 其他回放文件
     */
    @TableField(value = "TYPE")
    private Integer type;

    /**
     * 回放文件路径, json格式数组, 存储路径加格式
     */
    @TableField(value = "FILE_LIST")
    private String fileList;

    /**
     * 描述信息
     */
    @TableField(value = "described")
    private String described;

    /**
     * 创建时间
     */
    @TableField(value = "created_time", fill = FieldFill.INSERT)
    private Date createdTime;

    /**
     * 更新时间
     */
    @TableField(value = "updated_time", fill = FieldFill.INSERT_UPDATE)
    private Date updatedTime;

    /**
     * 创建人
     */
    @TableField(value = "created_by", fill = FieldFill.INSERT)
    private Long createdBy;

    /**
     * 更新人
     */
    @TableField(value = "updated_by", fill = FieldFill.INSERT_UPDATE)
    private Long updatedBy;

    @TableField(value = "IS_DELETE")
    private Integer isDelete;

    @TableField(value = "IS_COMMON")
    private Integer isCommon;

    @TableField(value = "USER_ID")
    private Long userId;

    @TableField(value = "UNIQUE_ID")
    private String uniqueId;

    /**
     * 回放记录的状态, 0 上传中， 1 已上传
     */
    @TableField(value = "STATE")
    private Integer state;

    /**
     * 回放记录分组ID，目前仅公共的回放记录存在分组，私有的回放记录暂无该功能
     */
    @TableField(value = "GROUP_ID")
    private Long groupId;

    /**
     * 大样本试验方案运行批次
     */
    @TableField(value = "EXPERIMENT_BATCH_ID")
    private String experimentBatchId;

    /**
     * 本地输出路径
     */
    @TableField(value = "LOCAL_OUTPUT_DIR")
    private String localOutputDir;
}
