package com.vire.code.scenario.scenario.entity.vo.aer;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * AER解析脚本表InfoVO类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-04-29 09:23:15
 */
@Data
@ApiModel(value = "AerAnalysisScriptInfoVO", description = "AER解析脚本表InfoVO")
public class AerAnalysisScriptInfoVO {

    /**
     * ID
     */
    @ApiModelProperty("ID")
    private Long id;

    /**
     * 脚本名称
     */
    @ApiModelProperty("脚本名称")
    private String scriptName;

    /**
     * 脚本
     */
    @ApiModelProperty("脚本")
    private String script;

    @ApiModelProperty(value = "描述")
    private String description;

}
