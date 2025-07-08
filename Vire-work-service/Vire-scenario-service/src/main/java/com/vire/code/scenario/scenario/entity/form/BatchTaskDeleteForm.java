package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class BatchTaskDeleteForm {

    // 批量刪除
    @ApiModelProperty(value = "平台名称")
    private List<String> platformNameList;
}
