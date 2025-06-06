package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/25 8:35
 */
@Data
@ApiModel("删除平台参数")
public class PlatformDeleteBatchPara {

    @ApiModelProperty(value = "想定编辑id", required = true)
    @NotBlank(message = "想定编辑id不能为空")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;

    @ApiModelProperty(value = "平台名称",required = true)
    @NotBlank(message = "平台名称不能为空")
    private List<String> platformNames;

}
