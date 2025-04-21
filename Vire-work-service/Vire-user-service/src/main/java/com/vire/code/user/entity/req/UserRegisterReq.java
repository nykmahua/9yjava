package com.vire.code.user.entity.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;

/**
 * @author liaojc
 * @date 2024/8/28 11:35
 */
@ApiModel(value = "用户注册请求信息")
public class UserRegisterReq {

    @ApiModelProperty(value = "账户名")
    @NotBlank(message = "账户名不能为空")
    private String userName;

    /**
     * 该密码由前端进行了base64encode
     */
    @ApiModelProperty(value = "密码")
    @NotBlank(message = "密码不能为空")
    private String password;

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
