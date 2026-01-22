package com.vire.code.asset.center.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import com.vire.code.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * <p>
 * 使用说明轮播图实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 14:44:21
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("INSTRUCTION_BANNER")
@ApiModel(value = "InstructionBanner", description = "使用说明轮播图实体类")
public class InstructionBanner extends BaseEntity {

    /**
     * 一级标题
     */
    @ApiModelProperty("一级标题")
    @TableField("TITLE")
    private String title;

    /**
     * 二级标题
     */
    @ApiModelProperty("二级标题")
    @TableField("SUBTITLE")
    private String subtitle;

    /**
     * 图片URL
     */
    @ApiModelProperty("图片路径")
    @TableField("IMAGE_PATH")
    private String imagePath;

    /**
     * 使用说明模块ID
     */
    @ApiModelProperty("使用说明模块ID")
    @TableField("INSTRUCTION_MODULE_ID")
    private Long instructionModuleId;

    /**
     * 排序
     */
    @ApiModelProperty("排序")
    @TableField("SORT")
    private Integer sort;
}
