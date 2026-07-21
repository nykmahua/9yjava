package com.vire.code.user.entity.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author liaojc
 * 用户登录信息返回对象
 * @date 2024/8/23 9:01
 */
@ApiModel
public class UserLoginInfoResp {

    @ApiModelProperty(value = "账户ID")
    private Long id;

    @ApiModelProperty(value = "姓名")
    private String showName;

    @ApiModelProperty(value = "角色名")
    private String roleName;

    @ApiModelProperty(value = "签发的令牌")
    private String token;

    @ApiModelProperty(value = "是否为学员")
    private Integer isStudent;

    public Integer getIsStudent() {
        return isStudent;
    }

    public void setIsStudent(Integer isStudent) {
        this.isStudent = isStudent;
    }

    public Long getId() {
        return id;
    }

    public UserLoginInfoResp setId(Long id) {
        this.id = id;
        return this;
    }

    public String getShowName() {
        return showName;
    }

    public void setShowName(String showName) {
        this.showName = showName;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}
