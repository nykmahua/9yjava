package com.vire.code.behavior.entity.form.v2.behavior.library;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class BehaviorEditScriptRequest {

    @ApiModelProperty(value = "行为ID")
    @NotNull(message = "行为ID不能为空")
    private Long behaviorId;

    @ApiModelProperty(value = "脚本数据")
    @NotEmpty(message = "编辑脚本数据不能为空")
    private List<BehaviorEditScript> editScriptList;

    @Data
    public static class BehaviorEditScript {

        @ApiModelProperty(value = "文件ID")
        private Long id;

        @ApiModelProperty(value = "脚本")
        private String script;

    }
}
