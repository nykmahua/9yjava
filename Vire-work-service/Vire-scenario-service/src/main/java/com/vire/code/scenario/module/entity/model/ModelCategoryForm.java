package com.vire.code.scenario.module.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 实体类
 * </p>
 *
 * @author vire
 * @date 2024-03-21 16:07:07
 */
@Data
@TableName("MODEL_CATEGORY_FORM")
public class ModelCategoryForm implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "category_id", type = IdType.AUTO)
    private Long categoryId;

    @TableField("category_name")
    private String categoryName;

    @TableField("parent_id")
    private Long parentId;

    @TableField("current_category")
    private Long currentCategory;

    @TableField(value = "created_time", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    @TableField(value = "updated_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    @TableField(value = "created_by", fill = FieldFill.INSERT)
    private String createdBy;

    @TableField(value = "updated_by", fill = FieldFill.INSERT_UPDATE)
    private String updatedBy;

    @TableField("descrip")
    private String descrip;

    @TableField("current_level")
    private Long currentLevel;

    @TableField("icon")
    private String icon;

    @TableField("UUID")
    private String uuid;

    @TableField("TYPE")
    private String type;

    @TableField("JSON")
    private String json;

    @TableField("LIBRARY_ID")
    private Long libraryId;

    @TableField("PARAMETER_FILE_PATH")
    private String parameterFilePath;
    @TableField("AG_FILE_PATH")
    private String agFilePath;

    @TableField("DLL_FILE_PATHS")
    private String dllFilePaths;

    @TableField(value = "SHOW_PATH")
    private String showPath;

    @TableField(value = "ENGINE_PATH")
    private String enginePath;

    @TableField(value = "START_COMMIT_ID")
    private Long startCommitId;
    @TableField(value = "END_COMMIT_ID")
    private Long endCommitId;
    @TableField("IS_DELETED")
    private Integer isDeleted;
    @TableField(value = "LIBRARY_UNIQUE_ID")
    private String libraryUniqueId;

    /**
     * 可见性
     */
    @TableField(value = "VISIBILITY")
    private Integer visibility;

    /**
     * 是否集成模型的分类
     */
    @TableField(value = "IS_INTEGRATION")
    private Integer isIntegration;

    /**
     * 标签
     */
    @TableField(value = "LABEL")
    private String label;

}
