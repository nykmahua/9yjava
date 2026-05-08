package com.vire.code.scenario.scenario.entity.model;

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
 * 脚本函数库实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-05-08 09:14:32
 */
@Data
@TableName("SCRIPT_FUNCTION_LIBRARY")
@ApiModel(value = "ScriptFunctionLibrary", description = "脚本函数库实体类")
public class ScriptFunctionLibrary{

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 脚本名称
     */
    @ApiModelProperty("脚本名称")
    @TableField("NAME")
    private String name;


    /**
     * 文件ID
     */
    @ApiModelProperty("文件ID")
    @TableField("FILE_ID")
    private Long fileId;


    /**
     * 描述
     */
    @ApiModelProperty("描述")
    @TableField("DESCRIPTION")
    private String description;

    @ApiModelProperty(value = "文件名称")
    @TableField("FILE_NAME")
    private String fileName;

}
