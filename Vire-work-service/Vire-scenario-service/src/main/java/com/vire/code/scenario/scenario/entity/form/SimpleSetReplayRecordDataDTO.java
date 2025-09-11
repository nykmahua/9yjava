package com.vire.code.scenario.scenario.entity.form;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SimpleSetReplayRecordDataDTO {
    private Long id;
    private Long designId;
    private String designMethod;
    private String methodParams;
    //样本数量
    private Long dataSize;
    private String data;
    private String dataSetName;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    private Long createdBy;
    private Long updatedBy;
    private Integer isDelete;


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
}
