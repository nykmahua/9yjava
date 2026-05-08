package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


import lombok.Data;

/**
 * <p>
 * 脚本函数库VO类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-05-08 09:14:32
 */
@Data
@ApiModel(value = "ScriptFunctionLibraryVO", description = "脚本函数库VO类")
public class ScriptFunctionLibraryVO {

    @ApiModelProperty("ID")
    private Long id;

    @ApiModelProperty("脚本名称")
    private String name;

    @ApiModelProperty("文件ID")
    private Long fileId;

    @ApiModelProperty("描述")
    private String description;

    @ApiModelProperty(value = "脚本内容")
    private String scriptContent;

}
