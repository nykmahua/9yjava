package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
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

    @TableField("OPERATION_TOTAL")
    private Long operationTotal;

    @TableField("MISOPERATION_TOTAL")
    private Long misoperationTotal;

    @TableField("ERROR_MESSAGE")
    private String errorMessage;

    @TableField("CREATED_TIME")
    private Date createdTime;

    @TableField("UPDATED_TIME")
    private Date updatedTime;
}
