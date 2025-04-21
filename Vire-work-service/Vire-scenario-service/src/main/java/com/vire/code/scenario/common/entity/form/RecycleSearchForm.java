package com.vire.code.scenario.common.entity.form;

import com.vire.code.base.entity.req.BaseQueryForm;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author luohuanran@vire.cn
 * @date 2024/10/10 11:14
 */
@ApiModel(value = "回收站记录搜索内容")
@Data
public class RecycleSearchForm extends BaseQueryForm {

    @ApiModelProperty(value = "搜索内容")
    private String keyword;

    @ApiModelProperty(value = "记录的类型, 0想定, 1模型, 2案例, 3回放记录, 4指标体系, 5三维模型, 6二维图片, 7任务")
    @NotNull(message = "记录类型不能为空")
    private Integer type;

}
