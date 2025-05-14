package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2025/4/22 17:16
 */
@Data
public class AddMetricsToDesignPara {
    @NotBlank(message = "想定编辑id不能为空")
    @ApiModelProperty(value = "编辑id", required = true)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;

    @NotNull(message = "实验ID不能为空")
    @ApiModelProperty(value = "实验ID", required = true)
    private Long designId;

    @NotNull(message = "指标列表不能为空")
    @ApiModelProperty(value = "指标列表", required = true)
    private List<Long> metricIds;

}
