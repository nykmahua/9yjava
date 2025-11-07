package com.vire.code.base.entity.form;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Data
public class PageQuery {

    @NotNull(message = "请填写页码")
    @Min(value = 1, message = "页码最小值为1")
    @ApiModelProperty(value = "页码", required = true, example = "1")
    private Integer current = 1;

    @NotNull(message = "请填写每页展示数量")
    @Min(value = 1, message = "每页展示数量最小值为1")
    @ApiModelProperty(value = "每页展示数量", required = true, example = "10")
    private Integer size = 10;

    @JsonIgnore
    public <T> Page<T> page() {
        return new Page<>(this.getCurrent(), this.getSize());
    }

}
