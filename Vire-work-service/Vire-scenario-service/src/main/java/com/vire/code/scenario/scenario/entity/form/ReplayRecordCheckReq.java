package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/2 19:28
 */
@Data
public class ReplayRecordCheckReq {

    @ApiModelProperty("回放文件列表")
    @NotEmpty(message = "回放文件列表不能为空")
    private List<String> fileNames;

    @ApiModelProperty(value = "回放记录分组ID")
    @NotNull(message = "回放记录分组不能为空")
    private Long groupId;

}
