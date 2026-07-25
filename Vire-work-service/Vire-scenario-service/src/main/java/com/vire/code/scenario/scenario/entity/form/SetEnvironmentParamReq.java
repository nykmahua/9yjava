package com.vire.code.scenario.scenario.entity.form;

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
 * @since 2024/12/19 11:46
 */
@Data
public class SetEnvironmentParamReq {
    @ApiModelProperty(value = "想定编辑id", required = true)
    @NotBlank(message = "想定编辑id不能为空")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;

//    @ApiModelProperty(value = "参数列表", required = true)
//    @NotEmpty(message = "参数列表不能为空")
//    @Valid
//    private List<NameValueParam> paramList = new ArrayList<>();

    private Integer weatherType;
    private Integer weatherDensity;
    private Integer visiableDis;
    private Integer windSpeed;
    private Integer windDirection;
    private Integer onflowState;
    private Integer gustState;
    private Integer windShearState;
    private Integer seaTemperature;
    private Integer seaState;

    @Data
    @ApiModel("SetEnvironmentParamReq-NameValueParam")
    public static class NameValueParam {
        @ApiModelProperty(value = "参数名称", required = true)
        @NotBlank(message = "参数名称不能为空")
        private String name;
        @ApiModelProperty(value = "参数值", required = true)
        @NotNull(message = "参数值不能为null")
        private String value;
    }

}
