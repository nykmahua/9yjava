package com.vire.code.scenario.core.entity.model.scenario;

import com.baomidou.mybatisplus.annotation.*;
import com.vire.code.scenario.core.entity.model.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * <p>
 * 仿真想定表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-23 09:01:08
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("SXD_SCENARIO")
@ApiModel(value = "Scenario", description = "仿真想定表实体类")
public class Scenario extends BaseEntity {

    /**
     * 所属组ID
     */
    @ApiModelProperty("所属组ID")
    @TableField("GROUP_ID")
    private Long groupId;

    /**
     * 想定名称
     */
    @ApiModelProperty("想定名称")
    @TableField("SCENARIO_NAME")
    private String scenarioName;

    /**
     * 想定描述
     */
    @ApiModelProperty("想定描述")
    @TableField("DESCRIPTION")
    private String description;

    /**
     * 1 案例, 0场景
     */
    @ApiModelProperty("1 案例, 0场景")
    @TableField("IS_CASE")
    private Integer isCase;

    /**
     * 使用文件
     */
    @ApiModelProperty("使用文件")
    @TableField("USE_START_TXT")
    private String useStartTxt;

    /**
     * 标签
     */
    @ApiModelProperty("标签")
    @TableField("TAGS")
    private String tags;

    /**
     * 启动文件列表
     */
    @ApiModelProperty("启动文件列表")
    @TableField("START_UP_TXT")
    private String startUpTxt;

    /**
     * 正在使用的想定文件
     */
    @ApiModelProperty("正在使用的想定文件")
    @TableField("FILE_ID")
    private Long fileId;

    /**
     * 版本ID
     */
    @ApiModelProperty("版本ID")
    @TableField("VERSION_ID")
    private Long versionId;

}
