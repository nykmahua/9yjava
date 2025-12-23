package com.vire.code.scenario.core.entity.vo.scenario.scenario;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 平台列表 VO
 */

@Data
public class ScenarioVO {

    /**
     * 想定名称
     */
    @ApiModelProperty("想定名称")
    private String scenarioName;

    /**
     * 想定描述
     */
    @ApiModelProperty("想定描述")
    private String description;

    /**
     * 使用文件
     */
    @ApiModelProperty("使用文件")
    private String useStartTxt;

    /**
     * 标签
     */
    @ApiModelProperty("标签")
    private String tags;

    /**
     * 启动文件列表
     */
    @ApiModelProperty("启动文件列表")
    private List<String> startList;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private LocalDateTime createdTime;

    /**
     * 作者
     */
    @ApiModelProperty("作者")
    private String createdBy;
}
