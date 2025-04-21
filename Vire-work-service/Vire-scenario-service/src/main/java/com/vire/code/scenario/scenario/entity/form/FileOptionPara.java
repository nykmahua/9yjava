package com.vire.code.scenario.scenario.entity.form;

import com.vire.code.scenario.scenario.enums.FileOptionEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author limeijin@vire.cn
 * @since 2024/10/9 11:15
 */
@Data
public class FileOptionPara {
    @ApiModelProperty("文件操作")
    @NotNull(message = "操作类型不能为空")
    private FileOptionEnum option;
    @ApiModelProperty("文件名称")
    private String fileName = "";
    @ApiModelProperty("新名称")
    private String newFileName = "";
}
