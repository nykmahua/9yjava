package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotNull;

/**
 * @author liaojc
 * @date 2024/4/16 9:30
 */
@ApiModel(value = "武器数量", description = "武器数量")
public class WeaponNumForm {

    @NotNull(message = "id不能为空")
    @ApiModelProperty("id")
    private Long id;
    @NotNull(message = "数量不能为空")
    @ApiModelProperty("数量")
    private Integer num;

    public Long getId() {
        return id;
    }

    public WeaponNumForm setId(Long id) {
        this.id = id;
        return this;
    }

    public Integer getNum() {
        return num;
    }

    public WeaponNumForm setNum(Integer num) {
        this.num = num;
        return this;
    }
}
