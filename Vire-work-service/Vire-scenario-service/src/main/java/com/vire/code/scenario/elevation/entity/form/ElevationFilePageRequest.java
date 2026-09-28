package com.vire.code.scenario.elevation.entity.form;

import com.vire.code.entity.form.BaseQueryForm;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("高程文件分页查询参数")
public class ElevationFilePageRequest extends BaseQueryForm {

    @ApiModelProperty("文件名称关键字")
    private String keyword;
}
