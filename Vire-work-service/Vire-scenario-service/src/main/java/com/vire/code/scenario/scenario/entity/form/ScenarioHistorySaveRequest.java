package com.vire.code.scenario.scenario.entity.form;


import io.swagger.annotations.ApiModel;
import lombok.Data;

/**
 * <p>
 * 想定历史表创建请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-05-08 11:30:48
 */
@Data
@ApiModel(value = "SxdScenarioHistorySaveRequest", description = "想定历史表创建请求")
public class ScenarioHistorySaveRequest {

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
