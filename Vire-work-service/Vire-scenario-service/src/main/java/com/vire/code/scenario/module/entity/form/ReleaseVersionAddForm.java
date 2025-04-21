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
@ApiModel(value = "模型库版本发布")
public class ReleaseVersionAddForm {

    @ApiModelProperty(value = "模型库ID")
    @NotNull(message = "模型库ID不能为空")
    private Long libraryId;

    @ApiModelProperty(value = "版本名称")
    @NotBlank(message = "版本名称不能为空")
    @Length(max = 30, message = "名称最长为30个字符")
    private String name;

    @ApiModelProperty(value = "版本描述")
    @Length(max = 300, message = "描述最长为300个字符")
    private String described;
}
