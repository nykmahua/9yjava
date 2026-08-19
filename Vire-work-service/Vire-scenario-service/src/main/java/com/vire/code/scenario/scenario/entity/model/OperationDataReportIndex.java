package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;

@Data
@TableName("SXD_OPERATION_DATA_REPORT_INDEX")
public class OperationDataReportIndex {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField("REPLAY_ID")
    private Long replayId;

    @TableField("SOURCE_FINGERPRINT")
    private String sourceFingerprint;

    @TableField("STATUS")
    private String status;

    @TableField(value = "BUILD_TOKEN", updateStrategy = FieldStrategy.IGNORED)
    private String buildToken;

    @TableField("OPERATION_TOTAL")
    private Long operationTotal;

    @TableField("MISOPERATION_TOTAL")
    private Long misoperationTotal;

    @TableField(value = "ERROR_MESSAGE", updateStrategy = FieldStrategy.IGNORED)
    private String errorMessage;

    @TableField("CREATED_TIME")
    private Date createdTime;

    @TableField("UPDATED_TIME")
    private Date updatedTime;
}
