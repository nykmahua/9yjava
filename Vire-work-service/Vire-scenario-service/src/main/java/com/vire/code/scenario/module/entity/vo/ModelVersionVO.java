package com.vire.code.scenario.module.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


import lombok.Data;

/**
 * <p>
 * 模型库版本表VO类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-05-13 15:39:09
 */
@Data
@ApiModel(value = "ModelVersionVO", description = "模型库版本表VO类")
public class ModelVersionVO {

    /**
     * ID
     */
    @ApiModelProperty("ID")
    private Long id;

    /**
     * 版本名称
     */
    @ApiModelProperty("版本名称")
    private String versionName;

    /**
     * 本地路径
     */
    @ApiModelProperty("本地路径")
    private String localPath;

    /**
     * 模型库ID
     */
    @ApiModelProperty("模型库ID")
    private Long modelLibraryId;

    /**
     * 描述
     */
    @ApiModelProperty("描述")
    private String description;

}
