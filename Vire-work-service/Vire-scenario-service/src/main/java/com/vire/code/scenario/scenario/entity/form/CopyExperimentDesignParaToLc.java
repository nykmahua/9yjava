package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * @author limeijin@vire.cn
 * @since 2025/3/20 19:53
 */
@Data
public class CopyExperimentDesignParaToLc {
    /**
     * 方案id
     */
    @NotNull(message = "源方案id不能为空")
    @ApiModelProperty(value = "源方案id", required = true)
    private Long id;

    /**
     * 方案名称
     */
    @NotEmpty
    @ApiModelProperty(value = "新方案名称", required = true)
    private String name;

    /**
     * 描述
     */
    @ApiModelProperty(value = "描述")
    private String description;


    /**
     * 实验场景
     */
    @ApiModelProperty("实验场景")
    private String designScenario;

}
