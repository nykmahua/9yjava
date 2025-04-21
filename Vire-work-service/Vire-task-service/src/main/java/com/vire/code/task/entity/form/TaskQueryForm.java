package com.vire.code.task.entity.form;

import com.vire.code.base.entity.req.BaseQueryForm;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/12 10:46
 */
@Data
public class TaskQueryForm extends BaseQueryForm {

    @ApiModelProperty(value = "搜索内容")
    private String keyword;

    @ApiModelProperty(value = "仿真任务分组", allowableValues = "0, 1, 2, 3, 4")
    private Integer type;

    @ApiModelProperty(value = "仿真运行任务批次ID")
    private Long taskMId;
}
