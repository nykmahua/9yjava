package com.vire.code.evaluate.entity.form;

import com.vire.code.base.entity.form.PageQuery;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class DataSetQueryRequest extends PageQuery {

    @ApiModelProperty(value = "关键字")
    private String keyword;

}
