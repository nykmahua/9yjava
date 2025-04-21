package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 平台添加内部链接
 * @author luohuanran@vire.cn
 * @date 2024/9/24 15:44
 */
@ApiModel(value = "平台添加内部链接信息")
@Data
public class PlatformAddInternalLinkReq {

    @NotNull(message = "平台模型ID不能为空")
    private Long platformModelId;

    /**
     * 模型库名称
     */
    @ApiModelProperty(value = "模型库ID")
    @NotNull(message = "模型库ID不能为空")
    private Long libraryId;

    /**
     * 平台名称
     */
    @ApiModelProperty(value = "平台名称")
    @NotBlank(message = "平台名称不能为空")
    private String platformName;

    /**
     * 组件自定义名
     */
    @ApiModelProperty(value = "内部链接源组件名称")
    @NotBlank(message = "内部链接源组件名称不能为空")
    private String srcComponentName;

    /**
     * 组件名
     */
    @ApiModelProperty(value = "内部链接目标组件名称")
    @NotBlank(message = "内部链接目标组件名称不能为空")
    private String tgtComponentName;

}
