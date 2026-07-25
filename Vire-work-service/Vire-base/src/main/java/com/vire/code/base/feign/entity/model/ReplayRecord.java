package com.vire.code.base.feign.entity.model;

import lombok.Data;

import java.util.Date;

/**
 * 仿真运行回收文件
 *
 * @author luohuanran@vire.cn
 * @date 2024/9/2 19:21
 */
@Data
public class ReplayRecord {

    private Long id;

    private Long sourceId;

    private String name;

    /**
     * 回放文件类型,
     * 1 仿真运行后的回放文件
     * 2 其他回放文件
     */
    private Integer type;

    /**
     * 回放文件路径, json格式数组, 存储路径加格式
     */
    private String fileList;

    /**
     * 描述信息
     */
    private String described;

    /**
     * 创建时间
     */
    private Date createdTime;

    /**
     * 更新时间
     */
    private Date updatedTime;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 更新人
     */
    private Long updatedBy;

    private Integer isDelete;

    private Integer isCommon;

    private Long userId;

    private String uniqueId;

    /**
     * 回放记录的状态, 0 上传中， 1 已上传
     */
    private Integer state;

    /**
     * 回放记录分组ID，目前仅公共的回放记录存在分组，私有的回放记录暂无该功能
     */
    private Long groupId;

    /**
     * 大样本试验方案运行批次
     */
    private String experimentBatchId;

    /**
     * 本地输出路径
     */
    private String localOutputDir;
}
