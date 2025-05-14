package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;


/**
 * @author limeijin@vire.cn
 * @since 2024/12/17 9:32
 */
@Data
public class SetSimParamSettingReq {
    @ApiModelProperty(value = "想定编辑id", required = true)
    @NotBlank(message = "想定编辑id不能为空")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;

    @Valid
    private List<SetSimParamSettingParam> paramList = new ArrayList<>();

    @Data
    @ApiModel("SetSimParamSettingReq-SetSimParamSettingParam")
    public static class SetSimParamSettingParam {
        @NotBlank(message = "参数名称不能为空")
        @ApiModelProperty(value = "参数名称",required = true)
        private String name;
        @NotBlank(message = "参数值不能为空")
        @ApiModelProperty(value = "参数值",required = true)
        private String value;
    }

}
