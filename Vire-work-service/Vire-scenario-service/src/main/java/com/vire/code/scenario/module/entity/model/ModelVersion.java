package com.vire.code.scenario.module.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vire.code.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 模型库版本表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-05-13 15:39:09
 */
@Data
@TableName("MODEL_VERSION")
@ApiModel(value = "ModelVersion", description = "模型库版本表实体类")
public class ModelVersion{

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 版本名称
     */
    @ApiModelProperty("版本名称")
    @TableField("VERSION_NAME")
    private String versionName;


    /**
     * 本地路径
     */
    @ApiModelProperty("本地路径")
    @TableField("LOCAL_PATH")
    private String localPath;


    /**
     * 模型库ID
     */
    @ApiModelProperty("模型库ID")
    @TableField("MODEL_LIBRARY_ID")
    private Long modelLibraryId;


    /**
     * 描述
     */
    @ApiModelProperty("描述")
    @TableField("DESCRIPTION")
    private String description;

}
