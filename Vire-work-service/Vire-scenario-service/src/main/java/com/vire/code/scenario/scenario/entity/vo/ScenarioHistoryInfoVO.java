package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;


import lombok.Data;

/**
 * <p>
 * 想定历史表InfoVO类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-05-08 11:30:48
 */
@Data
@ApiModel(value = "ScenarioHistoryInfoVO", description = "想定历史表InfoVO")
public class ScenarioHistoryInfoVO {

    private Long id;

    private String scenarioName;

    private String described;

    private String coverUrl;

    private Long fileId;

    private String startUpTxt;

    private Integer isCase;

    private String usedStartTxt;

    private String tags;

    private Integer isRemote;

    private String scenarioFormat;

    private Long virwCount;

    private String scenarioImage;

    private Long scenarioId;

    private Long versionId;

}
