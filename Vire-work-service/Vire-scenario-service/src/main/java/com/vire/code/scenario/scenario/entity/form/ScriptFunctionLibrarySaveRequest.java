package com.vire.code.scenario.scenario.entity.form;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <p>
 * 脚本函数库创建请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-05-08 09:14:32
 */
@Data
@ApiModel(value = "ScriptFunctionLibrarySaveRequest", description = "脚本函数库创建请求")
public class ScriptFunctionLibrarySaveRequest {

    @ApiModelProperty(value = "脚本名称",required = true)
    @NotBlank(message = "脚本名称不能为空")
    private String name;

    @ApiModelProperty(value = "描述")
    private String description;

    @ApiModelProperty(value = "上传文件",required = true)
    @NotNull(message = "文件不能为空")
    private MultipartFile file;

}
