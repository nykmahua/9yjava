package com.vire.code.scenario.scenario.entity.form;

import com.vire.code.entity.form.BaseQueryForm;

import javax.validation.constraints.NotNull;

/**
 * @author liaojc
 * @date 2024/8/28 17:59
 */
public class GroupSearchForm extends BaseQueryForm {

    private Integer isCase = 1;

    public Integer getIsCase() {
        return isCase;
    }

    public void setIsCase(Integer isCase) {
        this.isCase = isCase;
    }
}
