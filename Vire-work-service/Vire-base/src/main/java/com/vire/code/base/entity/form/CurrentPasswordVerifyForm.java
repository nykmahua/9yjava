package com.vire.code.base.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

@Data
public class CurrentPasswordVerifyForm {

    @ApiModelProperty(value = "当前登录用户密码，UTF-8后Base64编码，与登录接口一致")
    @ToString.Exclude
    private String password;
}
