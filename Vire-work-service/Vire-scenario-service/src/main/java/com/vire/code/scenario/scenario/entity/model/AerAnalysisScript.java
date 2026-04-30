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
 * AER解析脚本表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-04-29 09:23:15
 */
@Data
@TableName("AER_ANALYSIS_SCRIPT")
@ApiModel(value = "AerAnalysisScript", description = "AER解析脚本表实体类")
public class AerAnalysisScript {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 脚本名称
     */
    @ApiModelProperty("脚本名称")
    @TableField("SCRIPT_NAME")
    private String scriptName;


    /**
     * 脚本
     */
    @ApiModelProperty("脚本")
    @TableField("SCRIPT")
    private String script;

    @ApiModelProperty(value = "描述")
    @TableField("DESCRIPTION")
    private String description;

    @ApiModelProperty(value = "输出格式")
    @TableField("OUTPUT_FORMAT")
    private String outputFormat;
}
