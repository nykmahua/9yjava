package com.vire.code.scenario.elevation.entity.form;

import com.vire.code.entity.form.BaseQueryForm;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("高程文件分页查询参数")
public class ElevationFilePageRequest extends BaseQueryForm {

    @ApiModelProperty("文件名称关键字")
    private String keyword;

    @NotNull(message = "场景ID不能为空")
    @ApiModelProperty(value = "当前打开场景的ID", required = true)
    private Long scenarioId;
}
