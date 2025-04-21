package com.vire.code.scenario.scenario.entity.form;

import com.vire.code.scenario.scenario.enums.PluginResourceTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/17 17:57
 */
@Data
public class UploadPluginResourceReq {
    @ApiModelProperty("资源名称")
    private String resourceName;
    @ApiModelProperty(value = "资源类型", required = true)
    @NotNull(message = "资源类型不能为空")
    private PluginResourceTypeEnum resourceType;
    @ApiModelProperty("备注")
    private String mark;
    @ApiModelProperty(value = "资源文件", required = true)
    @NotNull(message = "资源文件不能为空")
    private MultipartFile file;
}
