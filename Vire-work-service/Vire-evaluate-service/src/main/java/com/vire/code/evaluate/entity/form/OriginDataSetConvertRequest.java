package com.vire.code.evaluate.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * <p>
 * 原始数据集转换为评估数据集请求
 * </p>
 *
 * @author hefs@vire.cn
 * @since 2025-11-11 19:26:47
 */
@Data
@ApiModel(value = "OriginDataSetConvertRequest", description = "原始数据集转换为评估数据集请求")
public class OriginDataSetConvertRequest {

    @ApiModelProperty(value = "原始数据集ID列表", required = true)
    @NotEmpty(message = "至少需要一个原始数据集")
    private List<Long> originDataSetIds;

    @ApiModelProperty(value = "转换器ID", required = true)
    @NotNull(message = "转换器ID不可为空")
    private Long converterId;

    @ApiModelProperty(value = "新数据集名称", required = true)
    @NotBlank(message = "新数据集名称不可为空")
    private String newDataSetName;

}
