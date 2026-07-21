package com.vire.code.user.entity.response;

import cn.hutool.core.util.DesensitizedUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.NumberSerializers;
import com.fasterxml.jackson.databind.ser.std.StringSerializer;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.vire.code.user.annotations.Desensitize;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;

import java.util.Date;
import java.util.Objects;

/**
 * @author liaojc
 * @date 2024/8/26 11:03
 */
@ApiModel(value = "用户信息")
public class UserInfoResp {

    @ApiModelProperty(value = "用户ID")
    private Long id;

    @ApiModelProperty(value = "账户名称")
    private String userName;

    @ApiModelProperty(value = "姓名")
    private String showName;

    @ApiModelProperty(value = "性别, 1:男, 0:女")
    private Integer gender;

    @ApiModelProperty(value = "出生日期, xxx/")
    private String birthDate;

    @ApiModelProperty(value = "邮箱地址")
    private String email;

    @ApiModelProperty(value = "角色ID")
    private Long roleId;

    @ApiModelProperty(value = "角色名称")
    private String roleName;

    @ApiModelProperty(value = "电话号码, 中间被隐藏")
    @Desensitize(type = DesensitizedUtil.DesensitizedType.MOBILE_PHONE)
    private String phoneNumber;

    @ApiModelProperty(value = "注册日期, yyyy-MM-dd HH:mm:ss格式化")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date registerDate;

    @ApiModelProperty(value = "简介/描述")
    private String remark;

    @ApiModelProperty(value = "是否有效, [1有效, 0冻结]")
    private Integer valid;

    @ApiModelProperty(value = "过期时间")
    private Date expireTime;

    @ApiModelProperty(value = "是否处理登录状态, [1登录, 0未登录]")
    private Integer isLogin;

    @ApiModelProperty(value = "是否内置")
    private boolean inner;

    @ApiModelProperty(value = "是否为学员")
    private Integer isStudent;

    public Integer getIsStudent() {
        return isStudent;
    }

    public void setIsStudent(Integer isStudent) {
        this.isStudent = isStudent;
    }

    public boolean isInner() {
        return inner;
    }

    public void setInner(boolean inner) {
        this.inner = inner;
    }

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

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public Date getRegisterDate() {
        return registerDate;
    }

    public void setRegisterDate(Date registerDate) {
        this.registerDate = registerDate;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Integer getValid() {
        return valid;
    }

    public void setValid(Integer valid) {
        this.valid = valid;
    }

    public Date getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(Date expireTime) {
        this.expireTime = expireTime;
    }

    public Integer getIsLogin() {
        if (Objects.isNull(expireTime)) {
            return 0;
        }
        int i = expireTime.compareTo(new Date());
        return i >= 0 ? 1 : 0;
    }

    public void setIsLogin(Integer isLogin) {
        this.isLogin = isLogin;
    }

    public String getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(String birthDate) {
        this.birthDate = birthDate;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
