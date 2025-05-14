package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiParam;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2025/4/22 10:58
 */
@Data
public class GetScenarioXmtrPosWithTimelineListPara {
    @NotBlank(message = "想定编辑id不能为空")
    @ApiModelProperty(value = "编辑id", required = true)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;
    @ApiParam("是否包含接收机")
    private Boolean hasRcvr = false;
    @ApiParam(value = "采样间隔(s)", required = true)
    private double interval;

    @ApiParam("过滤平台所需平台")
    private List<String> platformList;
}
