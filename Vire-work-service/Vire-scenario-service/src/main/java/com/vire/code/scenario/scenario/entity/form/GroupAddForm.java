package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;

/**
 * @author liaojc
 * @date 2024/8/28 17:41
 */
@ApiModel(value = "想定组添加请求信息")
public class GroupAddForm {

    @ApiModelProperty(value = "项目名称")
    @NotBlank(message = "项目名称")
    @Length(max = 15, message = "名称最长为15个字符")
    private String name;

    @ApiModelProperty(value = "项目描述")
    @Length(max = 300, message = "描述最长为300个字符")
    private String remark;

    @ApiModelProperty(value = "是否案例")
    private Integer isCase;

    public Integer getIsCase() {
        return isCase;
    }

    public void setIsCase(Integer isCase) {
        this.isCase = isCase;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
