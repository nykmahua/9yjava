package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;



import lombok.Data;

/**
 * <p>
 * 脚本函数库InfoVO类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-05-08 09:14:32
 */
@Data
@ApiModel(value = "ScriptFunctionLibraryInfoVO", description = "脚本函数库InfoVO")
public class ScriptFunctionLibraryInfoVO {

    /**
     * ID
     */
    @ApiModelProperty("ID")
    private Long id;

    /**
     * 脚本名称
     */
    @ApiModelProperty("脚本名称")
    private String name;

    /**
     * 文件ID
     */
    @ApiModelProperty("文件ID")
    private Long fileId;

    /**
     * 描述
     */
    @ApiModelProperty("描述")
    private String description;

}
