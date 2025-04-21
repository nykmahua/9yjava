package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/17 10:14
 */
@Data
@ApiModel(value = "模型库版本复制")
public class CopyAddForm {

    @ApiModelProperty(value = "模型库ID")
    @NotNull(message = "模型库ID不能为空")
    private Long originLibraryId;
    @ApiModelProperty(value = "版本ID")
    @NotNull(message = "版本ID不能为空")
    private Long targetVersionId;

    @ApiModelProperty(value = "模型库名称", required = true)
    @Length(max = 15, message = "名称最长为15个字符")
    private String name;

    @ApiModelProperty(value = "模型库名称", required = true)
    @NotBlank(message = "模型库名称不能为空")
    @Length(max = 15, message = "名称最长为15个字符")
    private String nameEn;

    @ApiModelProperty("描述")
    @Length(max = 300, message = "描述最长为300个字符")
    private String description;

    @ApiModelProperty(value = "是否公共")
    private Integer common = 0;

}
