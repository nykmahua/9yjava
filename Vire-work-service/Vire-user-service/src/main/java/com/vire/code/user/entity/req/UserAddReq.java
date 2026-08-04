package com.vire.code.user.entity.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author liaojc
 * @date 2024/8/26 14:14
 */
@ApiModel(value = "用户添加请求信息")
public class UserAddReq {

    @ApiModelProperty(value = "账户名称, 不能为空")
    @NotBlank(message = "用户名不能为空")
    private String userName;

    @ApiModelProperty(value = "初始密码")
    @NotBlank(message = "初始密码不能为空")
    private String initPassword;

    @ApiModelProperty(value = "姓名, 不能为空")
//    @NotBlank(message = "姓名不能为空")
    private String showName;

    @ApiModelProperty(value = "性别,不能为空 [1:男, 0:女]")
    @NotNull(message = "性别不能为空")
//    @Min(value = 0, message = "数据错误")
//    @Max(value = 1, message = "数据错误")
    private Integer gender = 1;

    @ApiModelProperty(value = "出生日期,  xxxx年/xx月/xx日")
//    @NotBlank(message = "出生日期不能为空")
    private String birthDate;

    @ApiModelProperty(value = "电话号码, 中间被隐藏")
//    @NotBlank(message = "电话号码不能为空")
    private String phoneNumber;

    @ApiModelProperty(value = "邮箱地址")
    private String email;

    @ApiModelProperty(value = "角色不能为空")
//    @NotNull(message = "角色不能为空")
    private Long roleId;

    @ApiModelProperty(value = "简介")
    private String remark;

    @ApiModelProperty(value = "用户类型 [0:超级管理员, 1:教员, 2:学员]")
    private Integer isStudent;

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getInitPassword() {
        return initPassword;
    }

    public void setInitPassword(String initPassword) {
        this.initPassword = initPassword;
    }

    public String getShowName() {
        return showName;
    }

    public void setShowName(String showName) {
        this.showName = showName;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public String getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(String birthDate) {
        this.birthDate = birthDate;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Integer getIsStudent() {
        return isStudent;
    }

    public void setIsStudent(Integer isStudent) {
        this.isStudent = isStudent;
    }
}
