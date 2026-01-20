package com.vire.code.instruction.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import com.vire.code.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * <p>
 * 使用说明视频表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 14:44:22
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("INSTRUCTION_VIDEO")
@ApiModel(value = "InstructionVideo", description = "使用说明视频表实体类")
public class InstructionVideo extends BaseEntity {

    /**
     * 使用说明模块ID
     */
    @ApiModelProperty("使用说明模块ID")
    @TableField("INSTRUCTION_MODULE_ID")
    private Long instructionModuleId;

    /**
     * 视频标题
     */
    @ApiModelProperty("视频标题")
    @TableField("TITLE")
    private String title;

    /**
     * 视频地址
     */
    @ApiModelProperty("视频路径")
    @TableField("VIDEO_PATH")
    private String videoPath;

    /**
     * 封面图
     */
    @ApiModelProperty("封面路径")
    @TableField("COVER_PATH")
    private String coverPath;

    /**
     * 视频时长（秒）
     */
    @ApiModelProperty("视频时长（秒）")
    @TableField("DURATION")
    private Integer duration;

    /**
     * 排序
     */
    @ApiModelProperty("排序")
    @TableField("SORT")
    private Integer sort;
}
