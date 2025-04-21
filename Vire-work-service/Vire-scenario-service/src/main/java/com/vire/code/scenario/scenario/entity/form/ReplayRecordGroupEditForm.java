package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotNull;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/19 11:58
 */
@Data
public class ReplayRecordGroupEditForm {
    @ApiModelProperty(value = "分组id")
    @NotNull(message = "id不能为空")
    private Long id;

    @ApiModelProperty(value = "分组名称")
    @Length(max = 15, message = "分组名称最长为15个字符")
    private String name;
}