package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotNull;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/19 11:58
 */
@Data
public class GroupEditForm {
    @ApiModelProperty(value = "项目id")
    @NotNull(message = "id不能为空")
    private Long id;

    @ApiModelProperty(value = "项目名称")
    @Length(max = 15, message = "名称最长为15个字符")
    private String name;

    @ApiModelProperty(value = "项目描述")
    @Length(max = 300, message = "描述最长为300个字符")
    private String remark;

    @ApiModelProperty(value = "个人项目操作必传，当前登录用户密码，UTF-8后Base64编码")
    @ToString.Exclude
    private String password;
}
