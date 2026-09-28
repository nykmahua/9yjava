package com.vire.code.scenario.elevation.entity.model;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("SXD_ELEVATION_SCENARIO_RELATION")
public class ElevationScenarioRelation {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField("ELEVATION_FILE_ID")
    private Long elevationFileId;

    @TableField("SCENARIO_ID")
    private Long scenarioId;

    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
}
