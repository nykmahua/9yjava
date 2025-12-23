package com.vire.code.scenario.core.entity.form.scenario.platform;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/27 16:00
 */
@Data
public class EditPlatformParamForm {

    @ApiModelProperty("想定ID")
    @NotNull(message = "想定ID不能为空")
    private Long scenarioId;

    @ApiModelProperty("平台ID")
    @NotBlank(message = "平台ID不能为空")
    private Long platformId;

    @ApiModelProperty("参数")
    @Valid
    private List<Param> params = new ArrayList<>();

    @Data
    @ApiModel("EditPlatformParamForm-Param")
    public static class Param {

        @ApiModelProperty("参数名称")
        @NotBlank(message = "参数名称不能为空")
        private String paramName;

        @ApiModelProperty("参数值")
        @NotBlank(message = "参数值不能为null")
        private String value;
    }

}
