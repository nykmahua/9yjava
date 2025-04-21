package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;

/**
 * @author liaojc
 * @date 2024/8/28 17:41
 */
@Data
@ApiModel(value = "回放记录分组添加")
public class ReplayRecordGroupAddForm {

    @ApiModelProperty(value = "分组名称")
    @NotBlank(message = "分组名称")
    @Length(max = 15, message = "分组名称最长为15个字符")
    private String name;
}
