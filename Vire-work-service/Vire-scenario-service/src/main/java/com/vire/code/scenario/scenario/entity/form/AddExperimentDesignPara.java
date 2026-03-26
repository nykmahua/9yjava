package com.vire.code.scenario.scenario.entity.form;

import com.vire.code.scenario.scenario.enums.experiment.ExperimentDesignMethod;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/5 17:03
 */
@Data
@ApiModel("添加实验方案参数")
public class AddExperimentDesignPara {
    /**
     * 方案名称
     */
    @NotBlank(message = "方案名称不能为空")
    @ApiModelProperty(value = "方案名称", required = true)
    @Size(max = 50)
    private String name;
    /**
     * 设计方法
     */
    @ApiModelProperty(value = "设计方法", required = true)
    @NotNull(message = "设计方法不能为空")
    private ExperimentDesignMethod designMethod;
    /**
     * 描述
     */
    @ApiModelProperty("描述")
    @Size(max = 300)
    private String description;
    /**
     * 想定id
     */
    @NotNull(message = "想定id不能为空")
    @ApiModelProperty(value = "想定id", required = true)
    private Long scenarioId;
    /**
     * 启动文件
     */
    @NotBlank(message = "启动文件不能为空")
    @ApiModelProperty(value = "启动文件", required = true)
    private String startupFile;

}
