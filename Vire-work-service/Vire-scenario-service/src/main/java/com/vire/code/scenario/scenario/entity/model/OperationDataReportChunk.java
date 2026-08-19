package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("SXD_OPERATION_DATA_REPORT_CHUNK")
public class OperationDataReportChunk {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField("INDEX_ID")
    private Long indexId;

    @TableField("SECTION_TYPE")
    private Integer sectionType;

    @TableField("CHUNK_NO")
    private Integer chunkNo;

    @TableField("ROW_COUNT")
    private Integer rowCount;

    @TableField("DATA_JSON")
    private String dataJson;
}
