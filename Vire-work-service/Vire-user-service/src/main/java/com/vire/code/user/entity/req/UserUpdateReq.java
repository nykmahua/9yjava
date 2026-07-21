package com.vire.code.user.entity.req;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.deser.std.StringDeserializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author liaojc
 * @date 2024/8/26 11:15
 */
@ApiModel(value = "用户保存请求信息")
public class UserUpdateReq {

    @ApiModelProperty(value = "用户ID")
    @NotNull(message = "用户ID不能为空")
    private Long id;

    @ApiModelProperty(value = "账户名称")
    private String userName;

    @ApiModelProperty(value = "姓名")
//    @NotBlank(message = "姓名不能为空")
    private String showName;

    @ApiModelProperty(value = "性别 [1:男, 0:女]")
    @NotNull(message = "性别不能为空")
    @Min(value = 0, message = "数据错误")
    @Max(value = 1, message = "数据错误")
    private Integer gender;

    @ApiModelProperty(value = "出生日期,  xxxx年/xx月/xx日")
    private String birthDate;

    @ApiModelProperty(value = "电话号码, 中间被隐藏")
    private String phoneNumber;

    @ApiModelProperty(value = "邮箱地址")
    private String email;

    @ApiModelProperty(value = "角色不能为空")
    @NotNull(message = "角色不能为空")
    private Long roleId;

    @ApiModelProperty(value = "简介")
    private String remark;

    @ApiModelProperty(value = "是否为学员")
    private Integer isStudent;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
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
