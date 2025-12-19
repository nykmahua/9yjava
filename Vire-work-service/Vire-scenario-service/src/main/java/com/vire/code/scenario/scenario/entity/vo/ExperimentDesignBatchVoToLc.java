package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/5 15:51
 */
@Data
@ApiModel("方案设计-批量")
public class ExperimentDesignBatchVoToLc {

    /**
     * 方案ID
     */
    @ApiModelProperty("方案ID")
    private Long designId;
    /**
     * 方案名称
     */
    @ApiModelProperty("方案名称")
    private String name;
    /**
     * 设计方法
     */
    @ApiModelProperty("设计方法")
    private String designMethod;
    /**
     * 描述
     */
    @ApiModelProperty("描述")
    private String description;


    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    private String createdBy;
    private String updatedBy;
    private Integer isDelete;

    private List<ScenarioBatch> scenarioBatchList;

    @Data
    public static class ScenarioBatch {
        /**
         * 想定场景
         */
        @ApiModelProperty("想定场景")
        private String designScenario;
    }
}
