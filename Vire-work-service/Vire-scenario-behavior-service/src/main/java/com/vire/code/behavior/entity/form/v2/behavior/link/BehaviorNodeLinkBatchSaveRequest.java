package com.vire.code.behavior.entity.form.v2.behavior.link;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class BehaviorNodeLinkBatchSaveRequest {

    @ApiModelProperty(value = "行为ID")
    private Long behaviorId;

    @ApiModelProperty(value = "保存数据")
    private String behaviorJSON;
}
