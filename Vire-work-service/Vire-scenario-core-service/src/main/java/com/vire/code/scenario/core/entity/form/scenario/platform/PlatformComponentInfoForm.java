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

    @ApiModelProperty(value = "想定ID")
    private Long scenarioId;

    @ApiModelProperty(value = "平台ID")
    private Long platformId;

}
