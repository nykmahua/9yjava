package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ScenarioCreateFileForm {

    @ApiModelProperty(value = "想定编辑ID",required = true)
    @NotBlank(message = "想定编辑ID不能为空")
    private String scenarioEditId;

    @ApiModelProperty(value = "父级文件夹路径;比如ppp/lll")
    private String parentFolder;

    @ApiModelProperty(value = "文件名称",required = true)
    @NotBlank(message = "文件名称不能为空")
    private String fileName;

    @ApiModelProperty(value = "文件类型;file:文件;folder:文件夹",required = true)
    @NotBlank(message = "文件类型不能为空")
    private String fileType;
}
