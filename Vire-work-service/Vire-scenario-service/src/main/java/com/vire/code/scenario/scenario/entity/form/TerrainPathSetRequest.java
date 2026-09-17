package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

@Data
@ApiModel("高程文件路径设置参数")
public class TerrainPathSetRequest {

    @NotBlank(message = "想定编辑ID不能为空")
    @ApiModelProperty(value = "想定编辑ID", required = true)
    private String scenarioEditId;

    @NotBlank(message = "高程文件路径不能为空")
    @Pattern(regexp = "^[^\\r\\n]+$", message = "高程文件路径不能包含换行符")
    @ApiModelProperty(value = "高程文件路径", example = "D:\\terr\\duoge", required = true)
    private String geotiffPath;
}
