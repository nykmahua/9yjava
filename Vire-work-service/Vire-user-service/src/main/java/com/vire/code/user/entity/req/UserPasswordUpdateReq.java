package com.vire.code.user.entity.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.NotBlank;

/**
 * @author liaojc
 * @date 2024/8/26 13:50
 */
@ApiModel(value = "用户密码更新请求信息")
public class UserPasswordUpdateReq {

    @ApiModelProperty(value = "原密码")
    @NotBlank(message = "原密码不能为空")
    private String originPassword;

    @ApiModelProperty(value = "新密码")
    @NotBlank(message = "新密码不能为空")
    private String newPassword;

    public String getOriginPassword() {
        return originPassword;
    }

    public void setOriginPassword(String originPassword) {
        this.originPassword = originPassword;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}
