package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/9 13:42
 */
@Data
@ApiModel(value = "模型文献关系移除")
public class ModelLiteratureRemoveLinkForm {

    @ApiModelProperty(value = "平台模型ID")
    @NotNull(message = "平台模型ID不能为空")
    private Long modelId;
    @ApiModelProperty(value = "文献ID")
    @NotEmpty(message = "文献列表不能为空")
    private List<Long> literatureIds;
}
