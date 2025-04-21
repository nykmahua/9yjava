package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Objects;

/**
 * 平台删除内部链接
 *
 * @author luohuanran@vire.cn
 * @date 2024/9/24 15:44
 */
@ApiModel(value = "平台编辑组件参数信息")
@Data
public class PlatformEditComponentParamReq {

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
     * 组件名
     */
    @ApiModelProperty(value = "目标组件名称")
    @NotNull(message = "目标组件名称不能为空")
    private String tgtComponentName;

    @ApiModelProperty(value = "目标组件类型, type字段, 非moduleType")
    @NotBlank(message = "目标组件类型不能为空")
    private String tgtComponentType;

    /**
     * 组件名
     */
    @ApiModelProperty(value = "目标组件参数名称")
    @NotBlank(message = "目标组件参数名称不能为空")
    private String tgtParamName;

    @ApiModelProperty(value = "目标组件参数值")
    @NotNull(message = "目标组件参数值不能为空")
    private String tgtParamVal;

    private String tgtParamLevel;

    private String tgtParamUnit;

    public String getTgtParamLevel() {
        return Objects.isNull(tgtParamLevel) ? "" : tgtParamLevel;
    }
}
