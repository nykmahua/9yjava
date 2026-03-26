package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * @author limeijin@vire.cn
 * @since 2025/3/20 19:50
 */
@Data
public class EditExperimentDesignParaToLc {
    /**
     * 方案id
     */
    @NotNull(message = "方案id不能为空")
    @ApiModelProperty(value = "方案id", required = true)
    private Long id;

    /**
     * 方案名称
     */
    @NotEmpty
    @ApiModelProperty(value = "方案名称", required = true)
    @Size(max = 50)
    private String name;

    /**
     * 描述
     */
    @ApiModelProperty("描述")
    @Size(max = 300)
    private String description;

    /**
     * 实验场景
     */
    @ApiModelProperty("实验场景")
    private String designScenario;

    /**
     * 想定id
     */
    @ApiModelProperty(value = "想定id")
    private Long scenarioId;
    /**
     * 启动文件
     */
    @ApiModelProperty(value = "启动文件")
    private String startupFile;

}
