package com.vire.code.scenario.scenario.entity.form;

import com.vire.code.scenario.scenario.entity.dto.ScenarioConfig;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
public class DataCollectSchemeSetRequest {

    @ApiModelProperty(value = "想定编辑ID")
    @NotBlank(message = "想定编辑ID不可为空")
    private String scenarioEditId;

    @ApiModelProperty(value = "数据采集方案")
    private List<ScenarioConfig.DataCollectScheme> schemes;

}
