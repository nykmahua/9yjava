package com.vire.code.scenario.module.entity.model;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/10 10:53
 */
@Data
@TableName("MODEL_META_INFO")
public class ModelMetaInfo {

    /**
     * 模型名称
     */
    @TableId(value = "MODULE")
    private String module;

    @TableField("MODULE_CUSTOM_NAME")
    private String moduleCustomName;

    @TableField("CLASSIFICATION")
    private String classification;

    @TableField("MODEL_CLASSIFICATION")
    private String modelClassification;

    @TableField("MODEL_TYPE_FIR")
    private String modelTypeFir;

    @TableField("MODEL_TYPE_SEC")
    private String modelTypeSec;

    /**
     * 描述
     */
    @TableField(value = "DESCRIBED")
    private String described;

    @TableField("STATE")
    private String state;

    /**
     * 军标
     */
    @TableField(value = "SYMBOL")
    private String symbol;

    @TableField("SIMILARITY_TOTAL")
    private String similarityTotal;

    @TableField("SIMILARITY_COMP")
    private String similarityComp;

    @TableField("SIMILARITY_PERFORM")
    private String similarityPerform;

    @TableField("SIMILARITY_PROC")
    private String similarityProc;

    @TableField("SIMILARITY_WAR")
    private String similarityWar;

    /**
     * 图片资源名称
     */
    @TableField(value = "IMAGE_RESOURCE")
    private String imageResource;

    /**
     * 三维模型资源名称
     */
    @TableField(value = "THREE_RESOURCE")
    private String threeResource;

    @TableField(value = "SIDE")
    private String side;

    /**
     * 偏转角度
     */
    @TableField(value = "ADJUST_ANGLE")
    private Integer adjustAngle;

    @TableField(value = "CREATED_BY", fill = FieldFill.INSERT)
    private Long createdBy;

    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    @TableField(value = "UPDATED_BY", fill = FieldFill.INSERT_UPDATE)
    private Long updatedBy;

    @TableField(value = "UPDATED_TIME", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

}
