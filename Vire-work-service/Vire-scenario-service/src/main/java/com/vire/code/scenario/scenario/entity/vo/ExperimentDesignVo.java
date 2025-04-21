package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/5 15:51
 */
@Data
@ApiModel("方案设计")
public class ExperimentDesignVo {
    /**
     * 方案ID
     */
    @ApiModelProperty("方案ID")
    private Long id;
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
    /**
     * 想定id
     */
    @ApiModelProperty("想定id")
    private Long scenarioId;
    /**
     * 启动文件
     */
    @ApiModelProperty("启动文件")
    private String startupFile;


    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    private String createdBy;
    private String updatedBy;
    private Integer isDelete;
}
