package com.vire.code.behavior.entity.form.v2.behavior.library;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class BehaviorValidateScriptRequest {

    @ApiModelProperty(value = "行为ID")
    @NotNull(message = "行为ID不能为空")
    private Long behaviorId;
}
