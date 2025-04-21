package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/9 16:46
 */
@Data
public class SetEventItemReq {
    @ApiModelProperty(value = "想定编辑id", required = true)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @NotBlank(message = "想定编辑id不能为空")
    private String scenarioEditId;
    @ApiModelProperty(value = "文件路径", required = true)
    private String filePath;

    private List<Para> paraList = new ArrayList<>();

    @Data
    static public class Para {
        @ApiModelProperty(value = "是否添加",required = true)
        private String isAdd;
        @ApiModelProperty(value = "参数名称",required = true)
        private String name;
        @ApiModelProperty(value = "参数值",required = true)
        private String value;
    }
}
