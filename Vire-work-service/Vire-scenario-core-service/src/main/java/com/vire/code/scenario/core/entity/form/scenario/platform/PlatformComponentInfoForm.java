package com.vire.code.scenario.core.entity.form.scenario.platform;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/3 15:33
 */
@Data
public class PlatformComponentInfoForm {

    @ApiModelProperty(value = "想定编辑id", required = true)
    @NotBlank(message = "想定编辑id不能为空")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;
    @ApiModelProperty(value = "平台名称",required = true)
    @NotBlank(message = "平台名称不能为空")
    private String platName;

}
