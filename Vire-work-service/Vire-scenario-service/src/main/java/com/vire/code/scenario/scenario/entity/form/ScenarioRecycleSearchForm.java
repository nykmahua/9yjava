package com.vire.code.scenario.scenario.entity.form;

import com.vire.code.base.entity.req.BaseQueryForm;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author liaojc
 * @date 2024/8/29 14:08
 */
public class ScenarioRecycleSearchForm extends BaseQueryForm {

    @ApiModelProperty(value = "是否案例, 1案例, 0想定")
    private Integer isCase;
}
