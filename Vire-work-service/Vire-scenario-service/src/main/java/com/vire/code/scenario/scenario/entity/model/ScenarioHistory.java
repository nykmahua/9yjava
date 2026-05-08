package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vire.code.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 想定历史表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-05-08 11:30:48
 */
@Data
@TableName("SXD_SCENARIO_HISTORY")
@ApiModel(value = "ScenarioHistory", description = "想定历史表实体类")
public class ScenarioHistory {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField("SCENARIO_NAME")
    private String scenarioName;

    @TableField("DESCRIBED")
    private String described;

    @TableField("COVER_URL")
    private String coverUrl;

    @TableField("FILE_ID")
    private Long fileId;

    @TableField("START_UP_TXT")
    private String startUpTxt;

    @TableField("IS_CASE")
    private Integer isCase;

    @TableField("USED_START_TXT")
    private String usedStartTxt;

    @TableField("TAGS")
    private String tags;

    @TableField("IS_REMOTE")
    private Integer isRemote;

    @TableField("SCENARIO_FORMAT")
    private String scenarioFormat;

    @TableField("VIEW_COUNT")
    private Long viewCount;

    @TableField("SCENARIO_IMAGE")
    private String scenarioImage;

    @TableField("SCENARIO_ID")
    private Long scenarioId;

    @TableField("VERSION_ID")
    private Long versionId;

}
