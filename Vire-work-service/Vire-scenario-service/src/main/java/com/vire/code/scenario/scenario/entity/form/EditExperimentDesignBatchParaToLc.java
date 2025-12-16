package com.vire.code.scenario.scenario.entity.form;

import com.vire.code.scenario.scenario.enums.experiment.ExperimentDesignMethod;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class EditExperimentDesignBatchParaToLc {

    /**
     * 方案id
     */
    @ApiModelProperty(value = "方案id", required = true)
    private Long designId;

    /**
     * 方案名称
     */
    @NotBlank(message = "方案名称不能为空")
    @ApiModelProperty(value = "方案名称", required = true)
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
    private String description;

    /**
     * 实验场景
     */
    @ApiModelProperty("实验场景")
    private String designScenario;


    private List<ScenarioBatch> scenarioBatchList;

    @Data
    public static class ScenarioBatch {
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

}
